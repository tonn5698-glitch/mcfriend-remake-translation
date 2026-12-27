package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.donila.friend.McFriend;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/**
 * Навыки по сети для выделенного сервера и гостей LAN.
 *
 * <p>Прогресс живёт только на сервере. Раньше экраны навыков на клиенте
 * читали свой пустой профиль, и на сервере уровни «не росли», хотя в чат
 * приходило «новый уровень». Теперь:
 * <ul>
 * <li>сервер шлёт каждому игроку его профиль ({@link Зеркало}), когда тот
 *     меняется;</li>
 * <li>действия экранов (покупка узлов, отметки «уже показано») клиент шлёт
 *     обратно ({@link Действие}); сервер повторяет их в профиле игрока и
 *     сам проверяет, хватает ли очков.</li>
 * </ul>
 */
public final class НавыкиСеть {
    private static final int КАЖДЫЕ_ТИКОВ = 5;
    private static final Map<UUID, Long> ПОСЛАНО = new HashMap<UUID, Long>();
    private static final String РАЗДЕЛ = "\u0001";

    private НавыкиСеть() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(Зеркало.TYPE, Зеркало.CODEC);
        PayloadTypeRegistry.playC2S().register(Действие.TYPE, Действие.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Действие.TYPE, (д, context) -> context.server().execute(() -> НавыкиСеть.применить(context.player(), д)));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> НавыкиСеть.послать(handler.getPlayer(), true)));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> server.execute(() -> ПОСЛАНО.remove(handler.getPlayer().getUuid())));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ПОСЛАНО.clear());
        ServerTickEvents.END_SERVER_TICK.register(НавыкиСеть::тик);
    }

    private static void тик(MinecraftServer server) {
        if (server.getTicks() % КАЖДЫЕ_ТИКОВ != 0) {
            return;
        }
        for (ServerPlayerEntity игрок : server.getPlayerManager().getPlayerList()) {
            НавыкиСеть.послать(игрок, false);
        }
    }

    private static void послать(ServerPlayerEntity игрок, boolean всегда) {
        if (!ServerPlayNetworking.canSend(игрок, Зеркало.TYPE)) {
            return;
        }
        // Раньше снимок NBT строился и глубоко сравнивался каждые 5 тиков
        // на каждого игрока, даже без изменений. Теперь сравниваем счётчик
        // версии профиля; сам снимок строим только когда он вырос.
        long версия = WorldSkills.версияПрофиля(игрок.getUuid());
        // Раз в ~5 с шлём полный снимок в любом случае: вдруг какое-то поле
        // профиля поправили мимо изменено() — зеркало не должно залипать.
        if (!всегда && версия >= 0 && версия == ПОСЛАНО.getOrDefault(игрок.getUuid(), -2L) && игрок.server.getTicks() % 100 != 0) {
            return;
        }
        NbtCompound тег = WorldSkills.снимок(игрок.getUuid());
        ПОСЛАНО.put(игрок.getUuid(), версия);
        ServerPlayNetworking.send(игрок, new Зеркало(тег));
    }

    private static void применить(ServerPlayerEntity игрок, Действие д) {
        WorldSkills.под(игрок.getUuid());
        try {
            НавыкиСеть.выполнить(д.что(), д.арг());
        }
        catch (RuntimeException сбой) {
            McFriend.LOGGER.warn("Боря: действие навыков {} {} от {} не выполнено: {}", д.что(), д.арг(), игрок.getName().getString(), сбой.toString());
        }
        finally {
            WorldSkills.назад();
        }
        // Ответить сразу, чтобы экран не ждал следующего тика.
        НавыкиСеть.послать(игрок, false);
    }

    private static void выполнить(String что, List<String> а) {
        switch (что) {
            case "fight.take" -> FightProgress.взять(а.get(0));
            case "fight.tier" -> FightProgress.показатьСтупень(Integer.parseInt(а.get(0)));
            case "fight.shown" -> FightProgress.показать(НавыкиСеть.вЧисла(а.get(0)), НавыкиСеть.вСтроки(а.get(1)));
            case "fight.lock" -> FightProgress.замокСломан(Boolean.parseBoolean(а.get(0)));
            case "mine.take" -> MineProgress.взять(а.get(0));
            case "mine.tier" -> MineProgress.показатьСтупень(Integer.parseInt(а.get(0)));
            case "mine.shown" -> MineProgress.показать(НавыкиСеть.вЧисла(а.get(0)), НавыкиСеть.вСтроки(а.get(1)));
            case "mine.window" -> MineProgress.окноШахтыОткрылось();
            case "mine.back" -> MineProgress.вИгре();
            case "mine.pick" -> MineProgress.показатьКирку();
            case "branch.take" -> BranchPoints.взять(а.get(0), а.get(1), НавыкиСеть.илиNull(а.get(2)));
            case "borya.take" -> BoryaProgress.взять(а.get(0), а.get(1));
            case "tiers.show" -> SkillTiers.показать(а.get(0), Integer.parseInt(а.get(1)));
            default -> McFriend.LOGGER.warn("Боря: неизвестное действие навыков {}", что);
        }
    }

    private static String илиNull(String s) {
        return WorldSkills.НЕТ.equals(s) ? null : s;
    }

    static String числа(List<Integer> с) {
        if (с == null) {
            return WorldSkills.НЕТ;
        }
        StringBuilder b = new StringBuilder();
        for (Integer i : с) {
            if (b.length() > 0) {
                b.append(',');
            }
            b.append(i);
        }
        return b.toString();
    }

    static String строки(List<String> с) {
        return с == null ? WorldSkills.НЕТ : String.join(РАЗДЕЛ, с);
    }

    private static List<Integer> вЧисла(String s) {
        ArrayList<Integer> с = new ArrayList<Integer>();
        if (s == null || s.isEmpty() || WorldSkills.НЕТ.equals(s)) {
            return с;
        }
        for (String ч : s.split(",")) {
            с.add(Integer.parseInt(ч.trim()));
        }
        return с;
    }

    private static List<String> вСтроки(String s) {
        if (s == null || s.isEmpty() || WorldSkills.НЕТ.equals(s)) {
            return new ArrayList<String>();
        }
        return new ArrayList<String>(List.of(s.split(РАЗДЕЛ, -1)));
    }

    /** Сервер → клиент: профиль навыков этого игрока. */
    public record Зеркало(NbtCompound тег) implements CustomPayload {
        public static final CustomPayload.Id<Зеркало> TYPE = new CustomPayload.Id<Зеркало>(McFriend.id("skills_sync"));
        public static final PacketCodec<PacketByteBuf, Зеркало> CODEC = PacketCodec.of(Зеркало::записать, Зеркало::прочитать);

        private void записать(PacketByteBuf buf) {
            buf.writeNbt(this.тег);
        }

        private static Зеркало прочитать(PacketByteBuf buf) {
            NbtCompound тег = buf.readNbt();
            return new Зеркало(тег == null ? new NbtCompound() : тег);
        }

        public CustomPayload.Id<? extends CustomPayload> getId() {
            return TYPE;
        }
    }

    /** Клиент → сервер: действие экрана навыков. */
    public record Действие(String что, List<String> арг) implements CustomPayload {
        public static final CustomPayload.Id<Действие> TYPE = new CustomPayload.Id<Действие>(McFriend.id("skills_action"));
        public static final PacketCodec<PacketByteBuf, Действие> CODEC = PacketCodec.of(Действие::записать, Действие::прочитать);

        private void записать(PacketByteBuf buf) {
            buf.writeString(this.что, 64);
            buf.writeVarInt(this.арг.size());
            for (String s : this.арг) {
                buf.writeString(s, 8192);
            }
        }

        private static Действие прочитать(PacketByteBuf buf) {
            String что = buf.readString(64);
            int n = Math.min(buf.readVarInt(), 8);
            ArrayList<String> арг = new ArrayList<String>(n);
            for (int i = 0; i < n; ++i) {
                арг.add(buf.readString(8192));
            }
            return new Действие(что, арг);
        }

        public CustomPayload.Id<? extends CustomPayload> getId() {
            return TYPE;
        }
    }
}
