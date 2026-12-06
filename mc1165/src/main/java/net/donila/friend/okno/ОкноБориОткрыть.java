/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.minecraft.network.PacketByteBuf;

import net.donila.friend.McFriend;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;

public record ОкноБориОткрыть() implements CustomPayload
{
    public static final CustomPayload.Id<ОкноБориОткрыть> TYPE = new CustomPayload.Id(McFriend.id("borya_window_open"));
    public static final PacketCodec<PacketByteBuf, ОкноБориОткрыть> CODEC = PacketCodec.unit(new ОкноБориОткрыть());

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }
}

