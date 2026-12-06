package net.donila.friend.neoforge;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Central bridge: queues Fabric-style callbacks and replays them on NeoForge events. */
public final class Bridge {
    private Bridge() {}

    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted> SERVER_STARTED = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping> SERVER_STOPPING = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped> SERVER_STOPPED = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.StartTick> SERVER_TICK_PRE = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick> SERVER_TICK_POST = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndWorldTick> WORLD_TICK_POST = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents.Load> WORLD_LOAD = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load> ENTITY_LOAD = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Unload> ENTITY_UNLOAD = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback> COMMANDS = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.player.UseBlockCallback> USE_BLOCK = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.player.AttackBlockCallback> ATTACK_BLOCK = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.player.UseEntityCallback> USE_ENTITY = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.player.AttackEntityCallback> ATTACK_ENTITY = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.player.UseItemCallback> USE_ITEM = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.After> BREAK_BLOCK = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDamage> AFTER_DAMAGE = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDeath> AFTER_DEATH = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Join> PLAYER_JOIN = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect> PLAYER_QUIT = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AfterPlayerChange> PLAYER_CHANGED_WORLD = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.message.v1.ServerMessageEvents.ChatMessage> CHAT_MESSAGE = new ArrayList<>();
    public static final List<net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AfterRespawn> PLAYER_RESPAWN = new ArrayList<>();

    public static final Map<ResourceLocation, Payload<?>> PAYLOADS = new LinkedHashMap<>();
    public static final Map<EntityType<? extends LivingEntity>, java.util.function.Supplier<AttributeSupplier.Builder>> ATTRIBUTES = new LinkedHashMap<>();
    public static final List<Runnable> DEFERRED_ATTRIBUTES = new ArrayList<>();
    public static final Map<ResourceKey<CreativeModeTab>, List<net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntries>> TAB_ENTRIES = new LinkedHashMap<>();

    public interface Tri<A, B, C> { void accept(A a, B b, C c); }


    public static final class Payload<T extends CustomPacketPayload> {
        public final CustomPacketPayload.Type<T> type;
        public final StreamCodec<RegistryFriendlyByteBuf, T> codec;
        public final boolean toClient;
        public final Consumer<HandlerContext<T>> handler;
        public Payload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, boolean toClient, Consumer<HandlerContext<T>> handler) {
            this.type = type;
            this.codec = codec;
            this.toClient = toClient;
            this.handler = handler;
        }
    }

    /** Wrapped payload context exposing the Fabric-style server()/client()/player() methods. */
    public static final class HandlerContext<T extends CustomPacketPayload> {
        public final T payload;
        public final IPayloadContext context;
        public HandlerContext(T payload, IPayloadContext context) { this.payload = payload; this.context = context; }
    }

    public static void init() {
        // Атрибуты строятся только здесь, на EntityAttributeCreationEvent: в
        // конструкторе мода незеритовые держатели ещё не привязаны.
        net.donila.friend.entity.Атрибуты.приёмник = (тип, поставщик) -> ATTRIBUTES.put(тип, поставщик);
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(ServerTickEvent.Pre.class, e -> forEach(SERVER_TICK_PRE, c -> c.onStartTick(e.getServer()), "server tick"));
        bus.addListener(ServerTickEvent.Post.class, e -> forEach(SERVER_TICK_POST, c -> c.onEndTick(e.getServer()), "server tick"));
        bus.addListener(LevelTickEvent.Post.class, e -> {
            if (e.getLevel() instanceof ServerLevel sl) forEach(WORLD_TICK_POST, c -> c.onEndTick(sl), "world tick");
        });
        bus.addListener(ServerStartedEvent.class, e -> forEach(SERVER_STARTED, c -> c.onServerStarted(e.getServer()), "server started"));
        bus.addListener(ServerStoppingEvent.class, e -> forEach(SERVER_STOPPING, c -> c.onServerStopping(e.getServer()), "server stopping"));
        bus.addListener(ServerStoppedEvent.class, e -> forEach(SERVER_STOPPED, c -> c.onServerStopped(e.getServer()), "server stopped"));
        bus.addListener(LevelEvent.Load.class, e -> {
            if (e.getLevel() instanceof ServerLevel sl) {
                forEach(WORLD_LOAD, c -> c.onWorldLoad(sl.getServer(), sl), "world load");
            }
        });
        bus.addListener(EntityJoinLevelEvent.class, e -> {
            if (e.getLevel() instanceof ServerLevel sl) forEach(ENTITY_LOAD, c -> c.onLoad(e.getEntity(), sl), "entity load");
        });
        bus.addListener(EntityLeaveLevelEvent.class, e -> {
            if (e.getLevel() instanceof ServerLevel sl) forEach(ENTITY_UNLOAD, c -> c.onUnload(e.getEntity(), sl), "entity unload");
        });
        bus.addListener(RegisterCommandsEvent.class, e ->
                forEach(COMMANDS, c -> c.register(e.getDispatcher(), e.getBuildContext(), e.getCommandSelection()), "command registration"));
        bus.addListener(PlayerInteractEvent.RightClickBlock.class, e -> {
            for (var c : USE_BLOCK) {
                InteractionResult r;
                try { r = c.interact(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec()); }
                catch (Throwable t) { McFriendNeoForge.LOGGER.error("mcfriend use block callback failed", t); continue; }
                if (r != InteractionResult.PASS) { e.setCancellationResult(r); e.setCanceled(true); return; }
            }
        });
        bus.addListener(PlayerInteractEvent.LeftClickBlock.class, e -> {
            for (var c : ATTACK_BLOCK) {
                InteractionResult r;
                try { r = c.interact(e.getEntity(), e.getLevel(), e.getHand(), e.getPos(), e.getFace()); }
                catch (Throwable t) { McFriendNeoForge.LOGGER.error("mcfriend attack block callback failed", t); continue; }
                if (r != InteractionResult.PASS) { e.setCanceled(true); return; }
            }
        });
        bus.addListener(PlayerInteractEvent.EntityInteractSpecific.class, e -> {
            for (var c : USE_ENTITY) {
                InteractionResult r;
                try { r = c.interact(e.getEntity(), e.getLevel(), e.getHand(), e.getTarget(), null); }
                catch (Throwable t) { McFriendNeoForge.LOGGER.error("mcfriend use entity callback failed", t); continue; }
                if (r != InteractionResult.PASS) { e.setCancellationResult(r); e.setCanceled(true); return; }
            }
        });
        bus.addListener(AttackEntityEvent.class, e -> {
            for (var c : ATTACK_ENTITY) {
                InteractionResult r;
                try { r = c.interact(e.getEntity(), e.getEntity().level(), InteractionHand.MAIN_HAND, e.getTarget(), null); }
                catch (Throwable t) { McFriendNeoForge.LOGGER.error("mcfriend attack entity callback failed", t); continue; }
                if (r != InteractionResult.PASS) { e.setCanceled(true); return; }
            }
        });
        bus.addListener(BlockEvent.BreakEvent.class, e ->
                forEach(BREAK_BLOCK, c -> c.afterBlockBreak((Level) e.getLevel(), e.getPlayer(), e.getPos(), e.getState(), null), "block break"));
        bus.addListener(LivingDamageEvent.Post.class, e ->
                // Fabric передаёт базу, финал и «заблокировано ли щитом». NeoForge
                // на этой стадии знает только финальный урон: остальное — приближение.
                forEach(AFTER_DAMAGE, c -> c.afterDamage(e.getEntity(), e.getSource(), e.getNewDamage(), e.getNewDamage(), false), "after damage"));
        bus.addListener(LivingDeathEvent.class, e ->
                forEach(AFTER_DEATH, c -> c.afterDeath(e.getEntity(), e.getSource()), "after death"));
        bus.addListener(PlayerEvent.PlayerLoggedInEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                forEach(PLAYER_JOIN, c -> c.onPlayReady(sp.connection, new net.fabricmc.fabric.api.networking.v1.PacketSender() {}, sp.server), "player join");
            }
        });
        bus.addListener(PlayerEvent.PlayerLoggedOutEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                forEach(PLAYER_QUIT, c -> c.onPlayDisconnect(sp.connection, sp.server), "player quit");
            }
        });
        bus.addListener(PlayerEvent.PlayerChangedDimensionEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                ServerLevel from = sp.server.getLevel(e.getFrom());
                ServerLevel to = sp.server.getLevel(e.getTo());
                forEach(PLAYER_CHANGED_WORLD, c -> c.afterChangeWorld(sp, from, to), "player changed world");
            }
        });
        bus.addListener(PlayerEvent.PlayerRespawnEvent.class, e -> {
            if (e.getEntity() instanceof ServerPlayer sp) {
                // Fabric передаёт старого и нового игрока; моду нужен только новый
                // и признак «это не смерть, а переход из Края».
                forEach(PLAYER_RESPAWN, c -> c.afterRespawn(sp, sp, e.isEndConquered()), "player respawn");
            }
        });
        bus.addListener(net.neoforged.neoforge.event.ServerChatEvent.class, e ->
                forEach(CHAT_MESSAGE, c -> c.onChatMessage(
                        net.minecraft.network.chat.PlayerChatMessage.system(e.getRawText()),
                        e.getPlayer(), null), "chat message"));

        var modBus = ModLoadingContext.get().getActiveContainer().getEventBus();
        modBus.addListener(EntityAttributeCreationEvent.class, e -> {
            for (Runnable task : DEFERRED_ATTRIBUTES) {
                try { task.run(); }
                catch (Throwable t) { McFriendNeoForge.LOGGER.error("deferred attribute setup failed", t); }
            }
            ATTRIBUTES.forEach((type, supplier) -> {
                try { e.put(type, supplier.get().build()); }
                catch (Throwable t) { McFriendNeoForge.LOGGER.error("attribute registration failed for {}", type, t); }
            });
        });
        modBus.addListener(BuildCreativeModeTabContentsEvent.class, e -> {
            List<net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.ModifyEntries> entries = TAB_ENTRIES.get(e.getTabKey());
            if (entries == null) return;
            var wrapped = new net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries(e);
            for (var c : entries) {
                try { c.modifyEntries(wrapped); }
                catch (Throwable t) { McFriendNeoForge.LOGGER.error("mcfriend tab entries failed", t); }
            }
        });
        modBus.addListener(RegisterPayloadHandlersEvent.class, Bridge::registerPayloads);
    }

    /** Прогоняет слушателей: одного упавшего достаточно, чтобы не сорвать остальные. */
    private static <T> void forEach(List<T> listeners, Consumer<T> call, String what) {
        if (listeners.isEmpty()) return;
        for (T c : listeners) {
            try { call.accept(c); }
            catch (Throwable t) { McFriendNeoForge.LOGGER.error("mcfriend {} callback failed", what, t); }
        }
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        for (var p : PAYLOADS.values()) {
            if (p.codec == null) {
                McFriendNeoForge.LOGGER.warn("payload {} has no codec, skipped", p.type.id());
                continue;
            }
            try {
                registerOne(registrar, (Payload) p);
            } catch (Throwable t) {
                McFriendNeoForge.LOGGER.error("payload registration failed for {}", p.type.id(), t);
            }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends CustomPacketPayload> void registerOne(net.neoforged.neoforge.network.registration.PayloadRegistrar registrar, Payload<T> p) {
        if (p.toClient) {
            registrar.playToClient(p.type, p.codec, (payload, ctx) -> {
                if (p.handler != null) p.handler.accept(new HandlerContext<>(payload, ctx));
            });
        } else {
            registrar.playToServer(p.type, p.codec, (payload, ctx) -> {
                if (p.handler != null) p.handler.accept(new HandlerContext<>(payload, ctx));
            });
        }
    }

    public static <T extends CustomPacketPayload> void registerPayload(CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec, boolean toClient) {
        PAYLOADS.computeIfAbsent(type.id(), k -> new Payload<>(type, codec, toClient, null));
    }

    @SuppressWarnings("unchecked")
    public static <T extends CustomPacketPayload> boolean registerHandler(CustomPacketPayload.Type<T> type, Consumer<HandlerContext<T>> handler, boolean toClient) {
        Payload<?> old = PAYLOADS.get(type.id());
        boolean fresh = old == null || old.handler == null;
        Payload<T> typed = new Payload<>(type, old == null ? null : (StreamCodec<RegistryFriendlyByteBuf, T>) old.codec, toClient, handler);
        PAYLOADS.put(type.id(), typed);
        return fresh;
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }
}
