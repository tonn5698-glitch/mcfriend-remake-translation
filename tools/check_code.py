#!/usr/bin/env python3
"""Проверка всего кода мода: компиляция + поиск типичных поломок CFR.

Запуск: python3 tools/check_code.py [--task compileJava] [--skip-compile]
Отчёт: reports/check-report.txt
"""
from __future__ import annotations

import argparse
import re
import subprocess
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "src"
REPORT = ROOT / "reports" / "check-report.txt"

# Паттерны, которые почти всегда означают испорченную декомпиляцию.
CRITICAL = {
    "CFR GOTO",
    "CFR LambdaMetafactory",
    "CFR void-локаль",
    "intermediary-имя",
    "method ref in foreach",
}

PATTERNS = [
    ("CFR GOTO", re.compile(r"\*\*\s*GOTO\s+lbl-")),
    ("CFR LambdaMetafactory", re.compile(r"LambdaMetafactory\.metafactory")),
    ("CFR void-локаль", re.compile(r"\bvoid\s+(var\d+|[а-яА-ЯA-Za-z_]\w*)\s*=")),
    ("intermediary-имя", re.compile(r"\b(class|method|field)_\d+\b")),
    ("method ref in foreach", re.compile(r"for\s*\([^:]+:\s*\w+::")),
    # Информационные: не являются ошибками, но показывают, где декомпилятор
    # потерял дженерики (this/CAST в микшинах оставляем в покое).
    ("raw List", re.compile(r"\bList\s+[а-яА-ЯA-Za-z_]\w*\s*=|for\s*\(\s*List\s+[а-яА-ЯA-Za-z_]\w*\s*:")),
    ("raw Iterator", re.compile(r"\bIterator\s+[а-яА-ЯA-Za-z_]\w*\s*=|for\s*\(\s*Iterator\s+[а-яА-ЯA-Za-z_]\w*\s*:")),
    ("raw ArrayList", re.compile(r"\bArrayList\s+[а-яА-ЯA-Za-z_]\w*\s*=")),
    ("raw Optional", re.compile(r"\bOptional\s+[а-яА-ЯA-Za-z_]\w*\s*=")),
]


def scan_sources():
    findings = defaultdict(list)
    for path in sorted(SRC.rglob("*.java")):
        text = path.read_text(encoding="utf-8", errors="replace")
        for no, line in enumerate(text.splitlines(), 1):
            for name, rx in PATTERNS:
                if rx.search(line):
                    findings[name].append((path.relative_to(ROOT).as_posix(), no, line.strip()[:160]))
    return findings


# Все три загрузчика: раньше проверялся только Fabric, а ремап-регрессии
# портов ловились только ручным запуском игры.
PROJECTS = [
    ("fabric", ["./gradlew", "{task}", "--no-daemon", "--console=plain"], ROOT),
    ("neoforge", ["./gradlew", "-p", "neoforge", "{task}", "--no-daemon", "--console=plain"], ROOT),
    ("forge", ["./gradlew", "{task}", "--no-daemon", "--console=plain"], ROOT / "forge"),
]


def compile_project(task: str, cmd=None, cwd=None):
    cmd = cmd or ["./gradlew", task, "--no-daemon", "--console=plain"]
    proc = subprocess.run(
        [c.format(task=task) if "{task}" in c else c for c in cmd],
        cwd=cwd or ROOT,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        timeout=1800,
    )
    errors = []
    rx = re.compile(r"^\s*(.+?):(\d+): error: (.*)$")
    for line in proc.stdout.splitlines():
        m = rx.match(line)
        if m:
            errors.append((m.group(1), int(m.group(2)), m.group(3)))
    return proc.returncode, errors, proc.stdout


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--task", default="compileJava")
    ap.add_argument("--skip-compile", action="store_true")
    args = ap.parse_args()

    out = []
    out.append("=== Проверка кода mcfriend ===")
    out.append(f"Исходников: {len(list(SRC.rglob('*.java')))}")

    findings = scan_sources()
    out.append("\n=== Паттерны после декомпиляции ===")
    critical_patterns = 0
    for name, items in sorted(findings.items()):
        mark = "ОШИБКА" if name in CRITICAL else "инфо"
        out.append(f"[{mark}] {name}: {len(items)}")
        if name in CRITICAL:
            critical_patterns += len(items)
        for f, no, line in items[:12]:
            out.append(f"  {f}:{no}: {line}")
        if len(items) > 12:
            out.append(f"  ... и ещё {len(items) - 12}")
    if not findings:
        out.append("не найдено")

    errors = []
    code = 0
    if not args.skip_compile:
        out.append("\n=== Компиляция ===")
        for label, cmd, cwd in PROJECTS:
            pcode, perrors, _raw = compile_project(args.task, cmd, cwd)
            # Gradle печатает ошибки дважды (в логе задачи и в сводке failures).
            perrors = sorted({(f.strip(), int(no), msg.strip()) for f, no, msg in perrors})
            errors.extend((label, f, no, msg) for f, no, msg in perrors)
            if pcode != 0:
                code = pcode
            out.append(f"[{label}] код выхода: {pcode}, ошибок: {len(perrors)}")
        out.append("\n=== Ошибки компилятора ===")
        grouped = defaultdict(list)
        for label, f, no, msg in errors:
            grouped[(label, f)].append((no, msg))
        for (label, f), rows in sorted(grouped.items()):
            out.append(f"[{label}] {f}: {len(rows)}")
            for no, msg in rows:
                out.append(f"  {no}: {msg}")
        out.append(f"\nВсего ошибок: {len(errors)}")
        if not errors:
            out.append("компиляция всех загрузчиков прошла успешно")

    REPORT.parent.mkdir(parents=True, exist_ok=True)
    REPORT.write_text("\n".join(out) + "\n", encoding="utf-8")
    print("\n".join(out))
    print(f"\nОтчёт: {REPORT.relative_to(ROOT)}")

    return 1 if errors or critical_patterns else 0


if __name__ == "__main__":
    sys.exit(main())
