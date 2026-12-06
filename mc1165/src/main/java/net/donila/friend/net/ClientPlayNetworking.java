package net.donila.friend.net;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

/**
 * Клиентский шим поверх fabric-networking 1.16.5 с API 1.21.
 */
public final class ClientPlayNetworking {
    private ClientPlayNetworking() {
    }

    public interface PlayPayloadHandler<T extends CustomPayload> {
        void receive(T payload, Context context);
    }

    public record Context(MinecraftClient client, ClientPlayerEntity player) {
    }

    public static <T extends CustomPayload> void registerGlobalReceiver(CustomPayload.Id<T> id, PlayPayloadHandler<T> handler) {
        Identifier channel = id.id();
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(channel,
                (client, networkHandler, buf, responseSender) -> {
                    PacketCodec<PacketByteBuf, CustomPayload> codec = PayloadTypeRegistry.codec(channel);
                    if (codec == null) {
                        return;
                    }
                    T payload = cast(codec.decode(buf));
                    client.execute(() -> handler.receive(payload, new Context(client, client.player)));
                });
    }

    public static void send(CustomPayload payload) {
        Identifier channel = payload.getId().id();
        PacketCodec<PacketByteBuf, CustomPayload> codec = PayloadTypeRegistry.codec(channel);
        if (codec == null) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        codec.encode(buf, payload);
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(channel, buf);
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }
}
