#!/usr/bin/env python3
"""Build Vietnamese dialogue files from translation drafts.

Reads:
  translation/Translation-part1.json   (alive.md)
  translation/new/*.json               (18 files absent from the English reference jar)
Writes:
  assets/assets/mcfriend/lines_vi/<name>.md

Only the title line (# ...) and numbered reply lines are replaced.
Directive lines (приоритет, взгляд, голос, группа, ...) are copied unchanged.
Exits non-zero if any check fails; nothing is written for a failing file.
"""
import json, os, re, sys

BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(BASE, 'assets/assets/mcfriend/lines')
OUT = os.path.join(BASE, 'assets/assets/mcfriend/lines_vi')
TAG = re.compile(r'\[[^\]]+\]')
NUM = re.compile(r'^(\d+)\.(\s*)(.*)$')

def drafts():
    items = {}
    p1 = json.load(open(os.path.join(BASE, 'translation/Translation-part1.json'), encoding='utf-8'))
    items['alive'] = p1['lines']
    newdir = os.path.join(BASE, 'translation/new')
    for f in sorted(os.listdir(newdir)):
        if f.endswith('.json'):
            items[f[:-5]] = json.load(open(os.path.join(newdir, f), encoding='utf-8'))['lines']
    return items

# Source tags the mod does not recognize (the line is silent in both languages).
# (file, line key): (source tag, tag the mod understands)
TAG_FIX = {
    ('fishing_help', 'L9'): ('[голос мурчит]', '[мурчит]'),
}

def build(name, lines_map):
    src_path = os.path.join(SRC, name + '.md')
    src = open(src_path, encoding='utf-8').read().split('\n')
    out, errors = [], []
    for i, line in enumerate(src, 1):
        st = line.strip()
        if i == 1 and st.startswith('# '):
            key = 'H1'
            if key not in lines_map:
                errors.append('missing H1'); out.append(line); continue
            out.append(lines_map[key]); continue
        m = NUM.match(st)
        if not m:
            out.append(line); continue
        key = 'L%d' % i
        if key not in lines_map:
            errors.append(key + ' missing'); out.append(line); continue
        new_text = lines_map[key]
        src_cmp = line
        if (name, key) in TAG_FIX:
            a, b = TAG_FIX[(name, key)]
            src_cmp = line.replace(a, b)
        if TAG.findall(src_cmp) != TAG.findall(new_text):
            errors.append(key + ' tags differ')
        if '(' in new_text and '(' not in line:
            errors.append(key + ' new parenthesis')
        out.append('%s. %s' % (m.group(1), new_text))
    return '\n'.join(out), errors

def main():
    os.makedirs(OUT, exist_ok=True)
    failed = False
    for name, lines_map in drafts().items():
        text, errors = build(name, lines_map)
        if errors:
            failed = True
            print('FAIL', name, errors)
            continue
        open(os.path.join(OUT, name + '.md'), 'w', encoding='utf-8').write(text)
        print('ok  ', name)
    sys.exit(1 if failed else 0)

if __name__ == '__main__':
    main()
