package net.donila.friend.net;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * Шим поверх fabric-networking 1.16.5 с API 1.21:
 * registerGlobalReceiver(TYPE, (payload, context) -> ...) и send(player, payload).
 */
public final class ServerPlayNetworking {
    private ServerPlayNetworking() {
    }

    public interface PlayPayloadHandler<T extends CustomPayload> {
        void receive(T payload, Context context);
    }

    public record Context(MinecraftServer server, ServerPlayerEntity player) {
    }

    public static <T extends CustomPayload> void registerGlobalReceiver(CustomPayload.Id<T> id, PlayPayloadHandler<T> handler) {
        Identifier channel = id.id();
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.registerGlobalReceiver(channel,
                (server, player, networkHandler, buf, responseSender) -> {
                    PacketCodec<PacketByteBuf, CustomPayload> codec = PayloadTypeRegistry.codec(channel);
                    if (codec == null) {
                        return;
                    }
                    T payload = cast(codec.decode(buf));
                    server.execute(() -> handler.receive(payload, new Context(server, player)));
                });
    }

    public static void send(ServerPlayerEntity player, CustomPayload payload) {
        Identifier channel = payload.getId().id();
        PacketCodec<PacketByteBuf, CustomPayload> codec = PayloadTypeRegistry.codec(channel);
        if (codec == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        codec.encode(buf, payload);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, channel, buf);
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }
}
