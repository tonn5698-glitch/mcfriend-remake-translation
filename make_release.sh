#!/usr/bin/env bash
# Собирает ZIP-релизы для всех загрузчиков, чьи подпроекты уже собраны.
# Запуск: bash make_release.sh
set -euo pipefail
cd "$(dirname "$0")"
VERSION=$(grep -m1 "^version" build.gradle | sed "s/.*'\(.*\)'/\1/")

mkdir -p release

pack() {
    local loader="$1" dir="$2" name="$3" jar="${4:-}"
    if [[ -z "$jar" ]]; then
        jar=$(find "$dir" -maxdepth 3 -name '*.jar' ! -name '*sources*' 2>/dev/null | head -1 || true)
    fi
    if [[ -z "$jar" ]]; then
        echo "[пропуск] $loader: JAR не найден в $dir"
        return
    fi
    local zip="release/mcfriend-${name}.zip"
    rm -f "$zip"
    rm -rf "/tmp/opencode/release-$name"
    mkdir -p "/tmp/opencode/release-$name"
    cp "$jar" "/tmp/opencode/release-$name/mcfriend-$VERSION.jar"
    cp README.md "/tmp/opencode/release-$name/README.md" 2>/dev/null || true
    cp README.en.md "/tmp/opencode/release-$name/README.en.md" 2>/dev/null || true
    cp LICENSE_mcfriend "/tmp/opencode/release-$name/LICENSE.txt" 2>/dev/null || cp assets/LICENSE_mcfriend "/tmp/opencode/release-$name/LICENSE.txt" 2>/dev/null || true
    printf "Мод Боря $VERSION\nЗагрузчик: %s\nMinecraft: 1.21.1\n\nСтавить JAR в папку mods.\n\nBorya $VERSION\nLoader: %s\nMinecraft: 1.21.1\n\nPut the JAR into the mods folder.\n" "$loader" "$loader" > "/tmp/opencode/release-$name/INSTALL.txt"
    (cd "/tmp/opencode/release-$name" && zip -q -r "$OLDPWD/$zip" .)
    echo "[OK] $zip <- $jar"
}

pack Fabric build/libs fabric-1.21.1 build/libs/mcfriend-$VERSION.jar
pack NeoForge neoforge/build/libs neoforge-1.21.1 neoforge/build/libs/mcfriend-neoforge-$VERSION.jar
pack Forge forge/build/libs forge-1.21.1 forge/build/libs/mcfriend-forge-$VERSION.jar

echo
echo "Готово. Файлы в ./release/"
