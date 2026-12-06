package net.fabricmc.fabric.api.networking.v1;

import net.donila.friend.neoforge.Bridge;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerPlayNetworking {
    private ServerPlayNetworking() {}

    public interface PlayPayloadHandler<T extends CustomPacketPayload> {
        void receive(T payload, Context context);
    }

    public static final class Context {
        private final IPayloadContext delegate;
        public Context(IPayloadContext delegate) { this.delegate = delegate; }
        public MinecraftServer server() { return player().server; }
        public ServerPlayer player() { return (ServerPlayer) delegate.player(); }
        public IPayloadContext delegate() { return delegate; }
    }

    public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(CustomPacketPayload.Type<T> type, PlayPayloadHandler<T> handler) {
        return Bridge.registerHandler(type, h -> handler.receive(h.payload, new Context(h.context)), false);
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        Bridge.sendToPlayer(player, payload);
    }

    public static boolean canSend(ServerPlayer player, CustomPacketPayload.Type<?> type) {
        return Bridge.PAYLOADS.containsKey(type.id());
    }
}
