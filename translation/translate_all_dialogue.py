from pathlib import Path
import json, re, time, urllib.parse, urllib.request, sys

ROOT = Path("/home/ton/mcfriend-remake-translation")
SRC = ROOT / "assets/assets/mcfriend/lines"
OUT = ROOT / "assets/assets/mcfriend/lines_vi"
REPORT = ROOT / "translation/vi_translation_audit.txt"
TAG_RE = re.compile(r"\[[^\]]+\]")
NUM_RE = re.compile(r"^(\s*\d+\.\s*)(.*)$")

def has_cyrillic(text):
    return any(0x0400 <= ord(ch) <= 0x052F for ch in text)

def google_translate(text):
    params = urllib.parse.urlencode({
        "client": "gtx", "sl": "ru", "tl": "vi", "dt": "t", "q": text
    })
    url = "https://translate.googleapis.com/translate_a/single?" + params
    last = None
    for attempt in range(6):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
            with urllib.request.urlopen(req, timeout=20) as response:
                data = json.loads(response.read().decode("utf-8"))
            return "".join(part[0] for part in data[0] if part and part[0])
        except Exception as exc:
            last = exc
            time.sleep(min(8, 0.5 * (2 ** attempt)))
    raise RuntimeError("Google Translate request failed: " + repr(last))

def translate_items(items):
    result = {}
    prepared = []
    for idx, text in items:
        tags = []
        def hide(match):
            token = "QZXTAG%04dQZX" % len(tags)
            tags.append((token, match.group(0)))
            return token
        safe = TAG_RE.sub(hide, text)
        marker = "QZXLINE%05dQZX" % idx
        prepared.append((idx, marker, safe, tags))

    chunks, current, size = [], [], 0
    for item in prepared:
        piece_size = len(item[1]) + len(item[2]) + 2
        if current and size + piece_size > 2600:
            chunks.append(current)
            current, size = [], 0
        current.append(item)
        size += piece_size
    if current:
        chunks.append(current)

    for chunk in chunks:
        payload = "\n".join(marker + " " + safe for _, marker, safe, _ in chunk)
        translated = google_translate(payload)
        matches = list(re.finditer(r"QZXLINE(\d{5})QZX", translated))
        got = {}
        for j, match in enumerate(matches):
            end = matches[j + 1].start() if j + 1 < len(matches) else len(translated)
            got[int(match.group(1))] = translated[match.end():end].strip()
        for idx, marker, safe, tags in chunk:
            value = got.get(idx, "")
            if not value:
                single = google_translate(marker + " " + safe)
                match = re.search(r"QZXLINE\d{5}QZX\s*(.*)", single, re.S)
                value = match.group(1).strip() if match else ""
            if not value:
                raise RuntimeError("Translation marker missing for line index " + str(idx))
            for token, original_tag in tags:
                if token not in value:
                    raise RuntimeError("Tag placeholder lost on line index " + str(idx))
                value = value.replace(token, original_tag)
            value = value.strip().replace("(", ", ").replace(")", "")
            result[idx] = value
        time.sleep(0.08)
    return result

def main():
    OUT.mkdir(parents=True, exist_ok=True)
    source_files = sorted(SRC.glob("*.md"))
    existing = {p.stem for p in OUT.glob("*.md")}
    generated = 0
    translated_lines = 0
    skipped_parentheses = 0
    errors = []

    for file_no, src_path in enumerate(source_files, 1):
        out_path = OUT / src_path.name
        if out_path.exists():
            continue
        lines = src_path.read_text(encoding="utf-8").splitlines()
        todo = []
        kinds = {}
        for i, line in enumerate(lines):
            if i == 0 and line.startswith("# "):
                text = line[2:]
                if has_cyrillic(text):
                    todo.append((i, text))
                    kinds[i] = "heading"
                continue
            match = NUM_RE.match(line)
            if not match:
                continue
            text = match.group(2)
            if "(" in text:
                skipped_parentheses += 1
                continue
            if has_cyrillic(TAG_RE.sub("", text)):
                todo.append((i, text))
                kinds[i] = "numbered"

        try:
            translated = translate_items(todo) if todo else {}
            out_lines = []
            for i, line in enumerate(lines):
                if i in translated:
                    if kinds[i] == "heading":
                        out_lines.append("# " + translated[i])
                    else:
                        match = NUM_RE.match(line)
                        out_lines.append(match.group(1) + translated[i])
                    translated_lines += 1
                else:
                    out_lines.append(line)
            original = src_path.read_text(encoding="utf-8")
            out_path.write_text("\n".join(out_lines) + ("\n" if original.endswith("\n") else ""), encoding="utf-8")
            generated += 1
        except Exception as exc:
            errors.append((src_path.name, repr(exc)))
            print("ERROR", src_path.name, repr(exc), flush=True)
            continue

        if file_no % 20 == 0 or file_no == len(source_files):
            print("PROGRESS", file_no, "/", len(source_files), "new", generated,
                  "translated lines", translated_lines, "errors", len(errors), flush=True)

    validation = []
    russian_spoken = []
    for src_path in source_files:
        out_path = OUT / src_path.name
        if not out_path.exists():
            validation.append((src_path.name, "missing output"))
            continue
        src_lines = src_path.read_text(encoding="utf-8").splitlines()
        out_lines = out_path.read_text(encoding="utf-8").splitlines()
        if len(src_lines) != len(out_lines):
            validation.append((src_path.name, "line count differs"))
            continue
        for i, (source_line, out_line) in enumerate(zip(src_lines, out_lines), 1):
            source_match = NUM_RE.match(source_line)
            out_match = NUM_RE.match(out_line)
            if source_match and out_match:
                if TAG_RE.findall(source_match.group(2)) != TAG_RE.findall(out_match.group(2)):
                    validation.append((src_path.name, "tag mismatch line " + str(i)))
                if "(" not in source_match.group(2) and "(" in out_match.group(2):
                    validation.append((src_path.name, "new parenthesis line " + str(i)))
                spoken = TAG_RE.sub("", out_match.group(2))
                if "(" not in source_match.group(2) and has_cyrillic(spoken):
                    russian_spoken.append(src_path.name + ":" + str(i) + ":" + spoken)
            elif source_line != out_line and not (i == 1 and source_line.startswith("# ") and out_line.startswith("# ")):
                validation.append((src_path.name, "metadata changed line " + str(i)))

    report = [
        "McFriend Vietnamese dialogue audit",
        "Source Markdown files: %d" % len(source_files),
        "Pre-existing Vietnamese files preserved: %d" % len(existing),
        "New Vietnamese files generated: %d" % generated,
        "Translated headings/dialogue lines: %d" % translated_lines,
        "Parser-skipped source lines containing parentheses: %d" % skipped_parentheses,
        "Generation errors: %d" % len(errors)
    ]
    report.extend("GENERATION ERROR: %s %s" % item for item in errors)
    report.append("Validation errors: %d" % len(validation))
    report.extend("VALIDATION ERROR: %s %s" % item for item in validation)
    report.append("Remaining Cyrillic in spoken text: %d" % len(russian_spoken))
    report.extend("REMAINING: " + item for item in russian_spoken[:250])
    REPORT.write_text("\n".join(report) + "\n", encoding="utf-8")
    print("\n".join(report[:12]), flush=True)
    if errors or validation or len(list(OUT.glob("*.md"))) != len(source_files):
        sys.exit(1)

if __name__ == "__main__":
    main()

