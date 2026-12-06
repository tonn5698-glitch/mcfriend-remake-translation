package net.donila.friend.net;

import net.donila.friend.McFriend;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.donila.friend.net.PacketCodec;
import net.donila.friend.net.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

/** Игрок → сервер: «добыть N блоков», «отменить» или «закрыть окно» без заказа. */
public record ЗаказДобычиПакет(String блок, int надо, boolean отмена) implements CustomPayload {
    public static final CustomPayload.Id<ЗаказДобычиПакет> TYPE = new CustomPayload.Id(McFriend.id("mine_order"));
    public static final PacketCodec<PacketByteBuf, ЗаказДобычиПакет> CODEC = CustomPayload.codecOf(ЗаказДобычиПакет::write, ЗаказДобычиПакет::read);

    public CustomPayload.Id<? extends CustomPayload> getId() {
        return TYPE;
    }

    private void write(PacketByteBuf buf) {
        buf.writeString(this.блок);
        buf.writeVarInt(this.надо);
        buf.writeBoolean(this.отмена);
    }

    private static ЗаказДобычиПакет read(PacketByteBuf buf) {
        return new ЗаказДобычиПакет(buf.readString(), buf.readVarInt(), buf.readBoolean());
    }

    public static void принять(ЗаказДобычиПакет пакет, ServerPlayerEntity игрок) {
        if (!(игрок.getEntityWorld() instanceof ServerWorld мир)) {
            return;
        }
        for (net.donila.friend.entity.BoryaEntity боря : мир.getEntitiesByType(net.donila.friend.entity.ModEntities.BORYA,
                б -> б.isAlive() && б.хозяин() != null && б.хозяин().equals(игрок.getUuid()))) {
            if (пакет.отмена()) {
                боря.заказДобычи().сбросить();
            } else {
                боря.заказДобычи().начать(игрок.getUuid(), пакет.блок(), пакет.надо());
            }
            return;
        }
    }
}
