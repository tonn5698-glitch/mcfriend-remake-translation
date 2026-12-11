# Borya — a cat companion for Minecraft

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-3C8D2F?logo=minecraft&logoColor=white)](https://www.minecraft.net)
[![Fabric](https://img.shields.io/badge/loader-Fabric-DBD0B4?logo=fabric)](https://fabricmc.net)
[![NeoForge](https://img.shields.io/badge/loader-NeoForge-F16436)](https://neoforged.net)
[![Forge](https://img.shields.io/badge/loader-Forge-DEA15E)](https://files.minecraftforge.net)
[![Java](https://img.shields.io/badge/Java-21-E76F00?logo=openjdk&logoColor=white)](https://adoptium.net)
[![Version](https://img.shields.io/badge/version-1.5.19-blue)](https://github.com/tonn5698-glitch/mcfriend-remake-translation/releases)
[![Build](https://github.com/tonn5698-glitch/mcfriend-remake-translation/actions/workflows/multiloader-release.yml/badge.svg)](https://github.com/tonn5698-glitch/mcfriend-remake-translation/actions/workflows/multiloader-release.yml)
[![Languages](https://img.shields.io/badge/languages-RU%20%7C%20EN%20%7C%20VI-informational)](#languages)
[![License](https://img.shields.io/badge/license-All%20Rights%20Reserved%20(community%20port%20allowed)-lightgrey)](LICENSE)
[![Telegram](https://img.shields.io/badge/chat-Telegram-26A5E4?logo=telegram&logoColor=white)](https://t.me/+JkIBeXW3-i02MGVi)

> Bản tiếng Nga: [README.ru.md](README.ru.md) · English version: [README.en.md](README.en.md)

Borya (Боря) is a cat companion mod. He follows you, learns from you, talks,
digs, builds, chops trees, fishes, sleeps in a bed and fights mobs while
developing skill trees. Originally made by **DoNila**; this repository is a
community reverse-engineering, cleanup, localization and porting effort.

## Features

- **Companion** — follows you, comes when called, sleeps in a bed, gets fed and
  tired, and can be recalled with his inventory preserved.
- **Chat & voice** — built-in dialogue, plus an optional OpenAI-compatible model.
  The AI is **off by default**; the owner sets the endpoint, model and API key in
  `config/mcfriend.json`.
- **Skill trees** (`K`) — branches for combat, mining, building, animal husbandry,
  gardening and friendship. Each owner has their own skill points.
- **Mining orders** — Shift + right-click Borya, pick a block, and he mines it
  within 48 blocks and stores the drops in his bag.
- **Building** — `/build farm`, `/build house`, `/build trade`, with a
  "Self-mining" branch so he can gather materials on his own.
- **Fishing, tree chopping** and tool/armor use that follows his skills.
- **Wheel menu** (`R`) — quick orders such as "Follow me", "Get some wood",
  "Go to the mine", "Ask…".
- **Owner-only mode** — the `ownerOnly` setting limits gaze, unloading and some
  commands to the owner.
- **Languages** — Russian, English and Vietnamese. The interface and Borya's
  dialogue switch with the language picker in the `K` window, or with
  `/mcfriend lang vi|ru` on a server.

## Languages

| Language | Dialogue | Interface |
|---|---|---|
| Русский | `assets/mcfriend/lines/` | ✅ |
| English | `assets/mcfriend/lines_en/` | ✅ |
| Tiếng Việt | `assets/mcfriend/lines_vi/` (483 files) | ✅ (dialogue under review) |

If a translated dialogue file is missing, the Russian original is used.

## Install

1. Install Minecraft 1.21.1 with **Fabric Loader** (≥ 0.16) and **Fabric API**.
2. Download the jar from the
   [Releases](https://github.com/tonn5698-glitch/mcfriend-remake-translation/releases)
   page, or build it (below).
3. Put the jar in `mods/`. Do not keep two copies of the mod (same mod id).

NeoForge and Forge builds are produced by the multi-loader workflow; the
experimental 1.16.5 port lives in `mc1165/`.

## Configuration

`config/mcfriend.json` is created on first start. Useful fields:

| Field | Meaning |
|---|---|
| `language` | `ru`, `en` or `vi` |
| `boryaAi` | `true` to use the AI model (default `false`) |
| `url`, `model`, `apiKey` | your OpenAI-compatible endpoint (never committed) |
| `ownerOnly` | restrict gaze, unloading and commands to the owner |

Commands: `/mcfriend lang vi|ru` (dedicated servers and integrated servers).

## Build

```bash
./gradlew build
```

Requires **Java 21**. Output: `build/libs/mcfriend-<version>.jar`.
The build uses UTF-8 (`options.encoding` / `-Dfile.encoding`).

## Changelog (since 1.5.6)

| Version | Highlights |
|---|---|
| 1.5.19 | Own AI provider settings, fishing, skill window, repository cleanup, Vietnamese localization |
| 1.5.18 | Recall Borya, stop a trip, English dialogue, order mining |
| 1.5.17 | Per-owner skill points |
| 1.5.16 | `ownerOnly` setting, gaze and unload limited to the owner |
| 1.5.15 | "Build route" no longer cancels chopping and mining |
| 1.5.14 | Long-distance routes only; eats when satiety drops below 3 |
| 1.5.13 | Mace with wind gust, water and swimming, flowers and gifts |
| 1.5.12 | Borya no longer stands still when a grove is unreachable |
| 1.5.11 | Armor slots check the skill |
| 1.5.10 | Dialogue tone matched to the original; "purr" voice |
| 1.5.9 | Crash fix on startup; mace node |
| 1.5.8 | Fights skeletons without the "Skeletons" skill |
| 1.5.7 | English localization, owner nickname, enclosure |

Full history: `git log`.

## Credits and license

- Original mod: **DoNila** (`Copyright (c) 2026 DoNila`, All rights reserved).
- The author allowed the community to extend and port the mod without
  monetization — see [`docs/AUTHOR_PERMISSION.md`](docs/AUTHOR_PERMISSION.md).
- Contributing: see [`docs/CONTRIBUTING.md`](docs/CONTRIBUTING.md).
- Questions and bugs: the Telegram chat linked above.
