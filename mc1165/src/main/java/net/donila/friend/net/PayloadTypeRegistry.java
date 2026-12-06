package net.donila.friend.net;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

/**
 * Замена PayloadTypeRegistry из 1.20.5+.
 * Хранит кодеки по Identifier и отдаёт их транспорту при приёме/отправке.
 */
public final class PayloadTypeRegistry {
    private static final Map<Identifier, PacketCodec<PacketByteBuf, ? extends CustomPayload>> CODECS = new HashMap<>();

    private PayloadTypeRegistry() {
    }

    public static Types playC2S() {
        return new Types();
    }

    public static Types playS2C() {
        return new Types();
    }

    public static final class Types {
        public <T extends CustomPayload> void register(CustomPayload.Id<T> id, PacketCodec<PacketByteBuf, T> codec) {
            CODECS.put(id.id(), codec);
        }
    }

    @SuppressWarnings("unchecked")
    static PacketCodec<PacketByteBuf, CustomPayload> codec(Identifier id) {
        return (PacketCodec<PacketByteBuf, CustomPayload>) CODECS.get(id);
    }
}
