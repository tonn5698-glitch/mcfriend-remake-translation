#!/usr/bin/env python3
"""Полный tiny-v2 Yarn -> Mojang (классы + поля + методы) для MC 1.21.1.

NeoForge-агент мапил только классы: после его remap в байткоде оставались
Yarn-имена методов (Identifier.of, getServerWorld...), которых нет в Forge.
Здесь member-имена сопоставляются по (obf-владелец, obf-дескриптор, obf-имя)
между Fabric Yarn v2 и Mojang official mappings.
"""
import json
import os
import re
import sys
import urllib.request
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, 'yarn-to-mojang-full.tiny')

YARN_URL = 'https://maven.fabricmc.net/net/fabricmc/yarn/1.21.1+build.3/yarn-1.21.1+build.3.jar'
MOJANG_URLS = [
    'https://piston-data.mojang.com/v1/objects/2244b6f072256667bcd9a73df124d6c58de77992/client.txt',
    'https://piston-data.mojang.com/v1/objects/03f8985492bda0afc0898465341eb0acef35f570/server.txt',
]

def fetch(url, path):
    if not os.path.exists(path):
        with urllib.request.urlopen(url, timeout=120) as r, open(path, 'wb') as f:
            f.write(r.read())
    return path

yarn_jar = fetch(YARN_URL, os.path.join(HERE, 'mappings', 'yarn.tiny.jar'))
with zipfile.ZipFile(yarn_jar) as z:
    yarn_lines = z.read('mappings/mappings.tiny').decode('utf-8').splitlines()

texts = []
for url in MOJANG_URLS:
    p = fetch(url, os.path.join(HERE, 'mappings', os.path.basename(url)))
    texts.append(open(p, encoding='utf-8').read().splitlines())

PRIMS = {'void': 'V', 'boolean': 'Z', 'byte': 'B', 'char': 'C', 'short': 'S', 'int': 'I', 'long': 'J', 'float': 'F', 'double': 'D'}
class_re = re.compile(r'^(?P<mojang>[\w$./]+)\s*->\s*(?P<obf>[\w$./]+):\s*$')
method_re = re.compile(r'^\s*(?:\d+:\d+:)?(?P<ret>[\w$.\[\]]+)\s+(?P<name>[\w$]+)\s*\((?P<args>[^)]*)\)\s*->\s*(?P<obf>[\w$]+)\s*$')
field_re = re.compile(r'^\s*(?P<type>[\w$.\[\]]+)\s+(?P<name>[\w$]+)\s*->\s*(?P<obf>[\w$]+)\s*$')

mojang_classes, obf_from_mojang = {}, {}
for lines in texts:
    for line in lines:
        m = class_re.match(line)
        if m:
            mojang_classes[m.group('obf').replace('.', '/')] = m.group('mojang').replace('.', '/')
            obf_from_mojang[m.group('mojang')] = m.group('obf')

def jvm_type(t):
    t = t.strip()
    arr = ''
    while t.endswith('[]'):
        arr += '['
        t = t[:-2]
    if arr:
        return arr + jvm_type(t)
    if t in PRIMS:
        return PRIMS[t]
    return 'L' + obf_from_mojang.get(t, t).replace('.', '/') + ';'

members = {}
for lines in texts:
    cur = None
    for line in lines:
        m = class_re.match(line)
        if m:
            cur = m.group('obf').replace('.', '/')
            continue
        if cur is None:
            continue
        m = method_re.match(line)
        if m:
            args = [a for a in m.group('args').split(',') if a.strip()]
            desc = '(' + ''.join(jvm_type(a) for a in args) + ')' + jvm_type(m.group('ret'))
            members[('m', cur, desc, m.group('obf'))] = m.group('name')
            continue
        m = field_re.match(line)
        if m:
            members[('f', cur, jvm_type(m.group('type')), m.group('obf'))] = m.group('name')

# Дополнительные статические методы, добавленные Fabric API в ванильные классы.
# Ключ: (kind, obf owner, obf desc, named name)
EXTRA = {
    ('m', 'akr', '(Ljava/lang/String;Ljava/lang/String;)Lakr;', 'of'): 'fromNamespaceAndPath',
    ('m', 'akr', '(Ljava/lang/String;)Lakr;', 'ofVanilla'): 'withDefaultNamespace',
}

out = ['tiny\t2\t0\tofficial\tintermediary\tnamed\tmojang']
stats = {'class': 0, 'm': 0, 'f': 0, 'miss': 0}
for line in yarn_lines[1:]:
    p = line.split('\t')
    kind = p[0]
    if kind == 'CLASS':
        obf, inter, named = p[1], p[2], p[3]
        out.append('c\t' + obf + '\t' + inter + '\t' + named + '\t' + mojang_classes.get(obf, named))
        stats['class'] += 1
        # Fabric API добавила статические методы в Identifier: их нет в Yarn tiny.
        if obf == 'akr':
            for (extra_kind, extra_owner, extra_desc, extra_named), extra_mojang in EXTRA.items():
                out.append('\tm\t' + extra_desc + '\t' + extra_named + '\t' + extra_named
                           + '\t' + extra_named + '\t' + extra_mojang)
    elif kind in ('METHOD', 'FIELD'):
        owner, desc, obf_name, inter_name, named_name = p[1], p[2], p[3], p[4], p[5]
        short = 'm' if kind == 'METHOD' else 'f'
        mojang_name = members.get((short, owner, desc, obf_name))
        if mojang_name is None and short == 'm':
            mojang_name = EXTRA.get((short, owner, desc, named_name))
        if mojang_name is None:
            mojang_name = named_name
            stats['miss'] += 1
        # tiny v2: member-строка НЕ содержит owner — он задаётся предыдущей CLASS-строкой.
        out.append('\t' + short + '\t' + desc + '\t' + obf_name + '\t'
                   + inter_name + '\t' + named_name + '\t' + mojang_name)
        stats[short] += 1
    elif kind == 'c':
        out.append(line)
    elif kind == 'p':
        out.append(line)

open(OUT, 'w', encoding='utf-8').write('\n'.join(out) + '\n')

# Карта для ASM-патчера: после tiny-remap имена классов уже Mojang, но
# именаethodов/полей остаются Yarn — чиним их по ветке байткода.
def to_mojang_desc(desc):
    def sub(m):
        obf = m.group(1).replace('/', '.')
        moj = mojang_classes.get(obf)
        return 'L' + (moj if moj else m.group(1)) + ';'
    return re.sub(r'L([^;]+);', sub, desc)

member_json = {'classes': {}, 'methods': {}, 'fields': {}, 'global_methods': {}, 'global_fields': {}}
for yarn, obf in [(p[3], p[1]) for p in (l.split('\t') for l in yarn_lines) if p[0] == 'CLASS']:
    moj = mojang_classes.get(obf)
    if moj:
        member_json['classes'][yarn.replace('.', '/')] = moj

for yarn_line in yarn_lines[1:]:
    p = yarn_line.split('\t')
    if p[0] not in ('METHOD', 'FIELD'):
        continue
    owner_obf, desc_obf, obf_name, named_name = p[1], p[2], p[3], p[5]
    moj_owner = mojang_classes.get(owner_obf)
    moj_name = members.get(('m' if p[0] == 'METHOD' else 'f', owner_obf, desc_obf, obf_name))
    if not moj_owner or not moj_name or moj_name == named_name:
        continue
    key = named_name + '|' + to_mojang_desc(desc_obf)
    bucket = 'methods' if p[0] == 'METHOD' else 'fields'
    member_json[bucket].setdefault(moj_owner, {})[key] = moj_name
    gb = 'global_methods' if p[0] == 'METHOD' else 'global_fields'
    member_json[gb].setdefault(key, set()).add(moj_name)

for bucket in ('global_methods', 'global_fields'):
    member_json[bucket] = {k: next(iter(v)) for k, v in member_json[bucket].items() if len(v) == 1}

json_path = os.path.join(HERE, 'member-map.json')
with open(json_path, 'w', encoding='utf-8') as f:
    json.dump(member_json, f, ensure_ascii=False, separators=(',', ':'))
print(OUT, stats, json_path)
