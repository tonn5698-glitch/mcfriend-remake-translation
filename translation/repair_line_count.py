from pathlib import Path
import re, json, time, urllib.parse, urllib.request, concurrent.futures, sys

ROOT=Path('/home/ton/mcfriend-remake-translation')
SRC=ROOT/'assets/assets/mcfriend/lines'
OUT=ROOT/'assets/assets/mcfriend/lines_vi'
AUDIT=ROOT/'translation/vi_translation_audit.txt'
REPORT=ROOT/'translation/vi_line_repair_report.txt'
TAG_RE=re.compile(r'\[[^\]]+\]')
NUM_RE=re.compile(r'^(\s*\d+\.\s*)(.*)$')

def has_cyr(text):
    return any(0x0400 <= ord(ch) <= 0x052F for ch in text)

def google(text):
    q=urllib.parse.urlencode({'client':'gtx','sl':'ru','tl':'vi','dt':'t','q':text})
    url='https://translate.googleapis.com/translate_a/single?'+q
    last=None
    for attempt in range(6):
        try:
            req=urllib.request.Request(url,headers={'User-Agent':'Mozilla/5.0'})
            with urllib.request.urlopen(req,timeout=20) as res:
                data=json.loads(res.read().decode('utf-8'))
            return ''.join(part[0] for part in data[0] if part and part[0])
        except Exception as exc:
            last=exc
            time.sleep(min(8,0.5*(2**attempt)))
    raise RuntimeError(repr(last))

def one(text):
    tags=[]
    def hide(m):
        token='QZXTAG%04dQZX'%len(tags)
        tags.append((token,m.group(0)))
        return token
    safe=TAG_RE.sub(hide,text)
    value=google(safe)
    value=re.sub(r'\s+',' ',value).strip()
    for token,tag in tags:
        if token not in value:
            raise RuntimeError('lost tag placeholder '+token)
        value=value.replace(token,tag)
    return value.replace('(',' , ').replace(')','').strip()

report_lines=AUDIT.read_text(encoding='utf-8').splitlines()
files=[]
for line in report_lines:
    if line.startswith('VALIDATION ERROR: ') and line.endswith(' line count differs'):
        files.append(line[len('VALIDATION ERROR: '):-len(' line count differs')])
files=list(dict.fromkeys(files))
print('Files to repair:',len(files),flush=True)

jobs=[]
for name in files:
    source=(SRC/name).read_text(encoding='utf-8').splitlines()
    tasks=[]
    for i,line in enumerate(source):
        if i==0 and line.startswith('# '):
            text=line[2:]
            if has_cyr(text): tasks.append((i,'heading',text))
            continue
        m=NUM_RE.match(line)
        if m and '(' not in m.group(2) and has_cyr(TAG_RE.sub('',m.group(2))):
            tasks.append((i,'numbered',m.group(2)))
    jobs.append((name,source,tasks))

def work(item):
    name,source,tasks=item
    translated={}
    for idx,kind,text in tasks:
        translated[idx]=one(text)
    result=[]
    for i,line in enumerate(source):
        if i not in translated:
            result.append(line)
        elif i==0 and line.startswith('# '):
            result.append('# '+translated[i])
        else:
            m=NUM_RE.match(line)
            result.append(m.group(1)+translated[i])
    (OUT/name).write_text('\n'.join(result)+'\n',encoding='utf-8')
    return name,len(tasks)

done=[]
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:
    futures=[pool.submit(work,item) for item in jobs]
    for future in concurrent.futures.as_completed(futures):
        try:
            result=future.result()
            done.append(result)
            if len(done)%5==0:
                print('REPAIRED',len(done),'/',len(jobs),flush=True)
        except Exception as exc:
            print('REPAIR ERROR',repr(exc),flush=True)
            raise

# Validate all dialogue files and preserve every tag and parser metadata line.
validation=[]
source_files=sorted(SRC.glob('*.md'))
for src_path in source_files:
    out_path=OUT/src_path.name
    if not out_path.exists():
        validation.append((src_path.name,'missing'))
        continue
    a=src_path.read_text(encoding='utf-8').splitlines()
    b=out_path.read_text(encoding='utf-8').splitlines()
    if len(a)!=len(b):
        validation.append((src_path.name,'line count %d != %d'%(len(a),len(b))))
        continue
    for i,(x,y) in enumerate(zip(a,b),1):
        mx,my=NUM_RE.match(x),NUM_RE.match(y)
        if mx and my and TAG_RE.findall(mx.group(2))!=TAG_RE.findall(my.group(2)):
            validation.append((src_path.name,'tag mismatch line '+str(i)))
        elif not mx and not my and i!=1 and x!=y:
            validation.append((src_path.name,'metadata changed line '+str(i)))
        elif mx and my and '(' not in mx.group(2) and '(' in my.group(2):
            validation.append((src_path.name,'new parenthesis line '+str(i)))

REPORT.write_text(
    'Individually retranslated files: %d\nLines translated: %d\nValidation errors: %d\n'%(
        len(done),sum(n for _,n in done),len(validation)
    )+'\n'.join('%s: %s'%x for x in validation)+'\n',
    encoding='utf-8'
)
print('DONE files',len(done),'lines',sum(n for _,n in done),'validation errors',len(validation),flush=True)
if validation: sys.exit(1)

