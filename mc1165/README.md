# Порт «Бори» на Minecraft 1.16.5 (Fabric)

Статус: **в работе, не собирается полностью**. Это отдельный Gradle-проект,
корневая сборка 1.21.1 им не затрагивается.

## Сборка

```bash
./gradlew -p mc1165 build
```

Требуется Java 17+ (в моде 185 `record`, поэтому цель — Java 17, а не Java 8).
Скачивание Minecraft идёт через прокси из `mc1165/gradle.properties`
(`systemProp.https.proxyHost`), потому что Loom не читает переменные окружения.

## Что уже сделано

- Тулчейн: Loom 1.11.8, MC 1.16.5, Yarn `1.16.5+build.10`, Fabric API `0.42.0+1.16`.
- Слой совместимости `net.donila.friend.net`:
  - `CustomPayload`, `PacketCodec`, `PayloadTypeRegistry` — форма API 1.20.5+
    поверх каналов 1.16.5;
  - `ServerPlayNetworking` / `ClientPlayNetworking` — `registerGlobalReceiver(TYPE, (payload, context) -> ...)`
    и `send(player, payload)`.
- Слой совместимости `net.donila.friend.compat`:
  - `Текст` — `literal` / `translatable` / `keybind` / `empty`;
  - `Registries` — имена 1.21 поверх `net.minecraft.util.registry.Registry`.
- `net.donila.friend.client.compat.DrawContext` — рисование поверх `MatrixStack`.
- Механические замены по всем 424 классам:
  - `Text.literal/translatable/keybind/empty` → `Текст.*`;
  - `Identifier.of` → `new Identifier`;
  - `entity.getWorld()` → `entity.getEntityWorld()`;
  - импорты сети и `Registries`.

## Что осталось (по убыванию объёма)

1. **Рендереры сущностей** (`BoryaRenderer`, `FriendRenderer`, `PeeperRenderer`,
   `WalkerRenderer`): в 1.16.5 нет `EntityModelLayers` и `EntityRendererFactory`;
   модели создаются через `EntityModelLoader` / `TexturedModelData`.
2. **Пост-обработка экранов** (`SimpleFramebuffer`, `BuiltBuffer`, `RotationAxis`,
   `Matrix4f` из JOML) — переписать на `Framebuffer`, `BufferBuilder`, `Matrix4f`
   и `Quaternion` из 1.16.5.
3. **`HeightLimitView`** в debug-пробах — заменить на `World.getTopY(...)`.
4. **`DataTracker.SerializedEntry` → `DataTracker.Entry`**, `DataTracker.Builder`
   → `track(...)`.
5. **`GameEvent`** (1.19+) — слушатели событий мира в `Ears`.
6. **`RegistryKey` / `RegistryEntry`** для зачарований, структур и измерений.
7. **`net.minecraft.util.math.random.Random` → `java.util.Random`**.
8. **`ScreenHandlerType` + `FeatureSet`** → `ScreenHandlerType` 1.16.5.
9. **Data components** (`DataComponentTypes`, `FoodComponent`, `UnbreakableComponent`)
   → NBT и поля предметов.

## Правило

Не выдавать порт за рабочий, пока `./gradlew -p mc1165 build` не проходит и
JAR не запускается в игре. Проверять состав JAR:

```bash
unzip -l mc1165/build/libs/*.jar | grep -c '\.class'
```
