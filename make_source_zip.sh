#!/usr/bin/env bash
# Чистый архив исходников для команды разработчиков.
# Запуск: bash make_source_zip.sh  ->  release/mcfriend-src.zip
set -euo pipefail
cd "$(dirname "$0")"
python3 - <<'PY'
import zipfile
from pathlib import Path

root = Path('.')
out = Path('release/mcfriend-src.zip')
out.parent.mkdir(exist_ok=True)

include_dirs = ['src', 'src-intermediary', 'assets', 'tools', 'gradle', '.opencode']
include_files = [
    'build.gradle', 'settings.gradle', 'gradle.properties', 'gradlew', 'remap.sh',
    'make_release.sh', 'make_source_zip.sh', 'make_universal_release.sh', 'prepare_publish.sh',
    'README.md', 'README.en.md', 'FIXES.md', 'DESLOP.md',
    'LORE.md', 'SERVER.md', 'PORT_PLAN.md', 'LAUNCHER_SETUP.md',
    'jvm-args.txt', 'jvm-args-zgc.txt',
]
# незавершённые порты — исходники включаем, артефакты сборки нет
for loader in ['neoforge', 'forge']:
    include_files += [f'{loader}/build.gradle', f'{loader}/settings.gradle', f'{loader}/gradle.properties', f'{loader}/PORT_REPORT.md']
    include_dirs += [f'{loader}/src', f'{loader}/tools', f'{loader}/gradle/wrapper']

skip_parts = {'.gradle', '__pycache__', '.git', 'crash-reports'}
skip_suffixes = ('.jar', '.class', '.log', '.tmp', '.bak')

count = 0
with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED, compresslevel=9) as z:
    for name in include_files:
        p = root / name
        if p.is_file():
            z.write(p, name)
            count += 1
    for d in include_dirs:
        base = root / d
        if not base.exists():
            continue
        for p in base.rglob('*'):
            if not p.is_file():
                continue
            if any(part in skip_parts for part in p.parts):
                continue
            if p.name.endswith(skip_suffixes) and 'gradle-wrapper' not in p.name:
                continue
            z.write(p, p.as_posix())
            count += 1
print(f'{out}: {count} файлов')
PY
unzip -t release/mcfriend-src.zip | tail -1
ls -lh release/mcfriend-src.zip
