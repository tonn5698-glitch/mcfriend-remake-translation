#!/usr/bin/env bash
# Переводит собранный Fabric-JAR из intermediary в Yarn named.
# Порты Forge/NeoForge собираются из named-байткода: если положить туда
# обычный build/libs/mcfriend-X.jar, компиляция падает на первом же
# обращении к классу игры («cannot access class_1299»).
#
# Запуск: bash tools/make_named_jar.sh 1.5.33
# Кладёт tools-копии в neoforge/tools/ и forge/tools/, включая named Minecraft
# classpath для корректного remap полей, методов и mixin-аннотаций.
set -euo pipefail
cd "$(dirname "$0")/.."

VER="${1:-$(grep -m1 "^version" build.gradle | sed "s/.*'\(.*\)'/\1/")}"
SRC="build/libs/mcfriend-$VER.jar"
OUT="/tmp/opencode/named/mcfriend-$VER-named.jar"
STUBS="/tmp/opencode/named/minecraft-named-stubs-1.21.1.jar"
MC_INTERMEDIARY="/tmp/opencode/named/mc-intermediary.jar"
LOOM="$HOME/.gradle/caches/fabric-loom/1.21.1"
YARN="$LOOM/net.fabricmc.yarn.1_21_1.1.21.1+build.3-v2/mappings.tiny"

if [[ ! -f "$SRC" ]]; then echo "[стоп] нет $SRC — сначала ./gradlew build" >&2; exit 1; fi
for f in "$LOOM/minecraft-merged.jar" "$LOOM/intermediary-v2.tiny" "$YARN"; do
    [[ -f "$f" ]] || { echo "[стоп] нет $f" >&2; exit 1; }
done

# Класс-путь tiny-remapper: он не fat-jar, ему нужны ASM и mapping-io.
CP=$(python3 - <<'PY'
import glob, os
mods = os.path.expanduser('~/.gradle/caches/modules-2/files-2.1')
need = ['tiny-remapper-0.11.1.jar', 'asm-9.8.jar', 'asm-tree-9.8.jar',
        'asm-commons-9.8.jar', 'asm-analysis-9.8.jar', 'asm-util-9.8.jar',
        'mapping-io-0.7.1.jar']
out = []
for n in need:
    hits = glob.glob(os.path.join(mods, '**', n), recursive=True)
    if not hits:
        raise SystemExit('нет %s в кэше Gradle' % n)
    out.append(hits[0])
print(':'.join(out))
PY
)

mkdir -p /tmp/opencode/named

# 1. Официальные (обфусцированные) имена -> intermediary, чтобы у remapper
#    был classpath с классами игры.
if [[ ! -f /tmp/opencode/named/mc-intermediary.jar ]]; then
    echo "== minecraft: official -> intermediary =="
    java -cp "$CP" net.fabricmc.tinyremapper.Main \
        "$LOOM/minecraft-merged.jar" "$MC_INTERMEDIARY" \
        "$LOOM/intermediary-v2.tiny" official intermediary \
        "$LOOM/minecraft-merged.jar"
fi

# 2. Мод: intermediary -> named.
# tiny-remapper дописывает в существующий выходной JAR вместо перезаписи:
# без rm в нём оставались классы от прошлой сборки (ловили «Проверки»).
rm -f "$OUT"
echo "== мод: intermediary -> named =="
java -cp "$CP" net.fabricmc.tinyremapper.Main \
    "$SRC" "$OUT" "$YARN" intermediary named \
    "$MC_INTERMEDIARY" --mixin

# 3. Named Minecraft classpath нужен Tiny Remapper для разрешения членов и
#    переименования целей в mixin-аннотациях.
rm -f "$STUBS"
echo "== minecraft: intermediary -> named =="
java -cp "$CP" net.fabricmc.tinyremapper.Main \
    "$MC_INTERMEDIARY" "$STUBS" "$YARN" intermediary named \
    "$MC_INTERMEDIARY"

# 4. Раскладываем по портам.
cp "$OUT" "neoforge/tools/mcfriend-$VER-named.jar"
cp "$OUT" "forge/tools/mcfriend-$VER-named.jar"
cp "$STUBS" "neoforge/tools/minecraft-named-stubs-1.21.1.jar"

echo "== готово: $OUT =="
echo "Дальше: сгенерируй neoforge/tools/yarn-to-mojang.tiny, затем собери порты."
