package net.donila.friend.talk;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Llm;
import net.donila.friend.mind.Settings;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Box;

/**
 * Боря отвечает на обычный чат игроков через модель из Llm.
 * Слушает серверный чат, находит ближайшего Борю в пределах hearingRange
 * и асинхронно запрашивает ответ; в мир ответ возвращается на серверном потоке.
 */
public final class ChatWithBorya {
    private static final Map<UUID, Long> ПОСЛЕДНИЙ = new ConcurrentHashMap<>();
    private static final String СИСТЕМА =
        "Ты — Боря, добрый пушистый кот из Minecraft-мода. Ты живёшь рядом с игроком, " +
        "помогаешь по шахте, грядкам и зверям, немного боишься темноты, но храбрый. " +
        "Отвечай коротко, по-русски, одной-двумя фразами (до 140 символов), " +
        "тепло и по-дружески. Не используй переводы строк и не добавляй пояснений.";

    private static final String СИСТЕМА_VI =
        "Bạn là Borya, một chú mèo lông xù thân thiện trong mod Minecraft. Bạn sống cạnh người chơi, " +
        "giúp đỡ trong hầm mỏ, luống trồng và thú nuôi, hơi sợ bóng tối nhưng dũng cảm. " +
        "Trả lời ngắn gọn, bằng tiếng Việt, một đến hai câu (tối đa 140 ký tự), " +
        "ấm áp và thân thiện. Không xuống dòng và không giải thích thêm.";

    private static String системаДля(Settings s) {
        return "vi".equals(s.language()) ? СИСТЕМА_VI : СИСТЕМА;
    }

    private ChatWithBorya() {
    }

    public static void register() {
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ПОСЛЕДНИЙ.remove(handler.getPlayer().getUuid()));
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            Settings s = Settings.get();
            if (!s.enabled || !s.boryaAi || !s.настроен()) {
                return;
            }
            String текст = message.getContent().getString().trim();
            if (текст.isEmpty() || текст.startsWith("/")) {
                return;
            }
            long сейчас = System.currentTimeMillis();
            Long было = ПОСЛЕДНИЙ.get(sender.getUuid());
            if (было != null && сейчас - было < (long)Math.max(2, s.aiPauseSeconds) * 1000L) {
                return;
            }
            ServerWorld мир = sender.getServerWorld();
            List<BoryaEntity> список = мир.getEntitiesByClass(
                BoryaEntity.class,
                new Box(sender.getBlockPos()).expand(Math.max(4.0, s.hearingRange)),
                з -> з.isAlive() && !з.вОбмороке() && !з.isSleeping());
            if (список.isEmpty()) {
                return;
            }
            список.removeIf(з -> !з.мой((PlayerEntity)sender));
            if (список.isEmpty()) {
                return;
            }
            BoryaEntity боря = список.get(0);
            for (BoryaEntity з : список) {
                if (з.distanceTo(sender) < боря.distanceTo(sender)) {
                    боря = з;
                }
            }
            ПОСЛЕДНИЙ.put(sender.getUuid(), сейчас);
            final BoryaEntity цель = боря;
            String реплика = "Игрок " + sender.getName().getString() + " говорит: " + текст;
            Llm.спросить(системаДля(s), реплика,
                ответ -> мир.getServer().execute(() -> {
                    String коротко = ответ.replace('\n', ' ').replace('\r', ' ');
                    if (коротко.length() > 160) {
                        коротко = коротко.substring(0, 160);
                    }
                    цель.bubble().сказать(коротко, "спокойно", ChatWithBorya.class);
                    McFriend.LOGGER.info("Боря: ответил на чат: {}", коротко);
                }),
                ошибка -> мир.getServer().execute(() -> {
                    // Раньше ошибка только логировалась, а пауза «одна реплика
                    // в aiPauseSeconds» оставалась — казалось, что Боря
                    // замолчал навсегда (issue #27). Даём попробовать снова.
                    ПОСЛЕДНИЙ.remove(sender.getUuid());
                    McFriend.LOGGER.info("Боря: не смог ответить в чат — {}", ошибка.toString());
                }));
        });
    }
}
