/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.minecraft.network.PacketByteBuf;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record ОкноБориМир(int боря, List<Кусок> куски, long[] убрать) implements CustomPayload
{
    public static final CustomPayload.Id<ОкноБориМир> TYPE = new CustomPayload.Id(McFriend.id("borya_window_world"));
    public static final PacketCodec<PacketByteBuf, ОкноБориМир> CODEC = PacketCodec.ofStatic(ОкноБориМир::записать, ОкноБориМир::прочитать);

    private static void записать(PacketByteBuf buf, ОкноБориМир м) {
        buf.writeVarInt(м.боря);
        buf.writeVarInt(м.куски.size());
        for (Кусок к : м.куски) {
            buf.writeLong(к.где);
            buf.writeByteArray(к.блоки);
            buf.writeByteArray(к.небо);
            buf.writeByteArray(к.свет);
        }
        buf.writeVarInt(м.убрать.length);
        for (long где : м.убрать) {
            buf.writeLong(где);
        }
    }

    private static ОкноБориМир прочитать(PacketByteBuf buf) {
        int боря = buf.readVarInt();
        int сколько = buf.readVarInt();
        ArrayList<Кусок> куски = new ArrayList<Кусок>(сколько);
        for (int i = 0; i < сколько; ++i) {
            куски.add(new Кусок(buf.readLong(), buf.readByteArray(), buf.readByteArray(), buf.readByteArray()));
        }
        long[] убрать = new long[buf.readVarInt()];
        for (int i = 0; i < убрать.length; ++i) {
            убрать[i] = buf.readLong();
        }
        return new ОкноБориМир(боря, куски, убрать);
    }

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    public record Кусок(long где, byte[] блоки, byte[] небо, byte[] свет) {
    }
}

