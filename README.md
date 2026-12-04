# mcfriend-remake: Vietnamese translation (Work in Progress)

This is a fork of [Serj-Kir/mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake), a Fabric mod for Minecraft 1.21.1 (Java 21) featuring the companion "Borya".

The original project README is kept in [README.ru.md](README.ru.md).

**Status: early work in progress. Nothing here is translated yet and no release has been built from this fork.**

## Goals

- Add Vietnamese (`vi_vn`) as a selectable language.
- Translate the user-facing text: UI, chat messages, entity and item names, and Borya's dialogue.
- Keep all existing Russian and English content working.

## Plan

1. Language selection
   - Load the dialogue set according to the selected language.
   - Use Minecraft's language setting, with an optional per-player override.
2. Move hardcoded user-facing strings to translation keys (`Text.translatable`).
3. Create `vi_vn.json` from `en_us.json` and the new keys.
4. Translate Borya's dialogue. Condition tags such as `[тебе]`, `[впервые]`, `[пауза 1]` and face tags such as `[взгляд радость]` are code keys and stay unchanged. Only the spoken text is translated.
5. Add Vietnamese aliases for chat commands. The original commands stay available.
6. Translate debug and log messages last, if at all.

## What is intentionally NOT translated

- Java class and file names written in Cyrillic.
- State keys used in comparisons (for example `who.switched("...")`).
- Command names and web panel URLs, except through added aliases.

## Open questions

- How the face tags map to facial expressions.
- How the numbering prefix (`1. `) in dialogue files is stripped when read.
- Which of the 141 `Text.literal` calls are shown to players.

## Building

```bash
./gradlew build
```

Requires Java 21. The build uses UTF-8 encoding.

## Credits

Original mod by DoNila and the Serj-Kir fork. Translation work in this fork is in progress.
