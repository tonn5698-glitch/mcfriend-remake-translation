/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.io.IOException;
import java.util.function.Function;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.dimension.DimensionOptionsRegistryHolder;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.storage.LevelStorage;

@Environment(value=EnvType.CLIENT)
public final class ПроверкаКлиент {
    private static KeyBinding клавиша;
    private static int вошёлТиков;
    private static final int ДАТЬ_ПРОГРУЗИТЬСЯ = 40;
    private static boolean удалитьУход;
    private static int удалитьЧерез;

    private ПроверкаКлиент() {
    }

    public static void register() {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            return;
        }
        клавиша = KeyBindingHelper.registerKeyBinding((KeyBinding)new KeyBinding("key.mcfriend.check", InputUtil.Type.KEYSYM, 79, "category.mcfriend"));
        ClientTickEvents.END_CLIENT_TICK.register(ПроверкаКлиент::тик);
        ScreenEvents.AFTER_INIT.register((игра, экран, ширина, высота) -> {
            if (экран instanceof TitleScreen) {
                ScreenKeyboardEvents.afterKeyPress((Screen)экран).register((э, код, скан, моды) -> {
                    if (клавиша.matchesKey(код, скан) && игра.currentScreen == э) {
                        if (Screen.hasControlDown() && Screen.hasShiftDown()) {
                            ПроверкаКлиент.открытьУход(игра);
                        } else {
                            ПроверкаКлиент.открыть(игра);
                        }
                    }
                });
            }
        });
    }

    private static void тик(MinecraftClient игра) {
        IntegratedServer идёт = игра.getServer();
        if (идёт != null && Проверка.мусорный((MinecraftServer)идёт)) {
            удалитьУход = true;
        }
        if (удалитьУход && идёт == null && игра.currentScreen instanceof TitleScreen && --удалитьЧерез <= 0) {
            удалитьЧерез = 20;
            boolean bl = удалитьУход = !ПроверкаКлиент.удалитьМирУхода(игра);
        }
        while (клавиша.wasPressed()) {
            if (игра.currentScreen != null || игра.player == null) continue;
            ПроверкаКлиент.поставить(игра, Screen.hasShiftDown());
        }
        if (вошёлТиков >= 0 && игра.player != null && игра.currentScreen == null && ++вошёлТиков >= 40) {
            вошёлТиков = -1;
            ПроверкаКлиент.поставить(игра, false);
        }
    }

    private static void поставить(MinecraftClient игра, boolean дальше) {
        IntegratedServer сервер = игра.getServer();
        if (сервер != null) {
            сервер.execute(() -> Проверка.клавиша((MinecraftServer)сервер, дальше));
        }
    }

    private static void открытьУход(MinecraftClient игра) {
        if (!ПроверкаКлиент.удалитьМирУхода(игра)) {
            return;
        }
        вошёлТиков = 0;
        LevelInfo настройки = new LevelInfo("Боря: проверка ухода", GameMode.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), DataConfiguration.SAFE_MODE);
        Function<DynamicRegistryManager, DimensionOptionsRegistryHolder> измерения = WorldPresets::createDemoOptions;
        игра.createIntegratedServerLoader().createAndStart("borya-uhod-proverka", настройки, new GeneratorOptions(20261031L, true, false), измерения, (Screen)new TitleScreen());
    }

    private static boolean удалитьМирУхода(MinecraftClient игра) {
        if (!игра.getLevelStorage().levelExists("borya-uhod-proverka")) {
            return true;
        }
        try (LevelStorage.Session доступ = игра.getLevelStorage().createSessionWithoutSymlinkCheck("borya-uhod-proverka")) {
            доступ.deleteSessionLock();
            McFriend.LOGGER.info("ПРОВЕРКА | мусорный мир «{}» удалён", "Боря: проверка ухода");
            return true;
        }
        catch (IOException | RuntimeException беда) {
            McFriend.LOGGER.warn("ПРОВЕРКА | мусорный мир «{}» не удалил: {}", "Боря: проверка ухода", беда.toString());
            return false;
        }
    }

    private static void открыть(MinecraftClient игра) {
        вошёлТиков = 0;
        if (игра.getLevelStorage().levelExists("Проверка")) {
            игра.createIntegratedServerLoader().start("Проверка", () -> игра.setScreen((Screen)new TitleScreen()));
            return;
        }
        LevelInfo настройки = new LevelInfo("Проверка", GameMode.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), DataConfiguration.SAFE_MODE);
        Function<DynamicRegistryManager, DimensionOptionsRegistryHolder> измерения = WorldPresets::createDemoOptions;
        игра.createIntegratedServerLoader().createAndStart("Проверка", настройки, new GeneratorOptions(20261031L, true, false), измерения, (Screen)new TitleScreen());
    }

    static {
        вошёлТиков = -1;
    }
}

