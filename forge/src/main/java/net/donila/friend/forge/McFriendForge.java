package net.donila.friend.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Точка входа Forge-порта. Вся игровая логика берётся из переименованного
 * байткода Fabric-мода (tiny-remapper), шимы net.fabricmc.* переводят её API
 * в события/сеть/регистрации Forge.
 */
@Mod(McFriendForge.MOD_ID)
public final class McFriendForge {
    public static final String MOD_ID = "mcfriend";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static boolean gameInitialized;
    private static boolean clientInitialized;

    public McFriendForge() {
        LOGGER.info("Боря: инициализация Forge-порта");
        Bridge.init();
        initGame();
        // Клиентские события Forge (RegisterRenderers, RegisterKeyMappings,
        // RegisterMenuScreens) срабатывают в конструкторе Minecraft ещё до
        // FMLCommonSetupEvent. Раньше initClient() ждал common setup, поэтому
        // рендеры/клавиши/экраны не успевали зарегистрироваться: Боря был без
        // рендерера (NPE EntityRenderDispatcher.shouldRender) — issue #80.
        initClient();
    }

    public static void initGame() {
        if (gameInitialized) return;
        gameInitialized = true;
        var registries = RegistryAccessHack.unfreeze();
        try {
            new net.donila.friend.McFriend().onInitialize();
            Bridge.registerPayloads();
            LOGGER.info("Боря: игровая логика Fabric ({} классов) инициализирована", "полная");
        } catch (Throwable t) {
            LOGGER.error("Боря: ошибка инициализации серверной части", t);
        } finally {
            RegistryAccessHack.refreeze(registries);
        }
    }

    private static void initClient() {
        if (!FMLEnvironment.dist.isClient() || clientInitialized) return;
        clientInitialized = true;
        try {
            ClientBridge.init();
            new net.donila.friend.client.McFriendClient().onInitializeClient();
            LOGGER.info("Боря: клиентский мост инициализирован, renderers={}, keys={}",
                    ClientBridge.RENDERERS.size(), ClientBridge.KEY_MAPPINGS.size());
        } catch (Throwable t) {
            LOGGER.error("Боря: ошибка инициализации клиентской части", t);
        }
    }

}
