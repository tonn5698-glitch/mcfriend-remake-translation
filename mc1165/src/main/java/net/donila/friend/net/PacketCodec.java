package net.donila.friend.net;

import net.minecraft.network.PacketByteBuf;

/**
 * Аналог PacketCodec из 1.20.5+, но для сети 1.16.5.
 * Кодек умеет только писать/читать из PacketByteBuf — этого хватает:
 * в 1.16.5 нет ни реестровых буферов, ни DataComponent'ов.
 */
public interface PacketCodec<B extends PacketByteBuf, V> {
    void encode(B buf, V value);

    V decode(B buf);
}
