package net.donila.friend.skills;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

/**
 * Свои очки для веток «Садовничество», «Животноводство» и «Дружба».
 *
 * <p>Раньше эти ветки покупались за общие очки Бори: одно и то же очко
 * можно было потратить сразу в четырёх деревьях. Теперь у каждой ветки
 * отдельный кошелёк, и очки приходят только от её собственных дел:
 * грядки, звери и цветы/время рядом с игроком.
 */
public final class BranchPoints {
    private static final Map<String, Long> ОПОВЕЩЕНО = new HashMap<String, Long>();
    private static final long ОПОВЕЩАТЬ_НЕ_ЧАЩЕ = 1200L;

    private BranchPoints() {
    }

    /** Русское имя ветки — для сообщений в чате. */
    public static String название(String ветка) {
        return switch (ветка) {
            case "garden" -> "Садовничество";
            case "herd" -> "Животноводство";
            case "friend" -> "Дружба";
            case "build" -> "Строительство";
            default -> "Боря";
        };
    }

    public static boolean своя(String ветка) {
        return "garden".equals(ветка) || "herd".equals(ветка) || "friend".equals(ветка) || "build".equals(ветка);
    }

    public static int очки(String ветка) {
        WorldSkills п = WorldSkills.get();
        return switch (ветка) {
            case "garden" -> Math.max(0, п.очкиСада);
            case "herd" -> Math.max(0, п.очкиСтада);
            case "friend" -> Math.max(0, п.очкиДружбы);
            case "build" -> Math.max(0, п.очкиСтройки);
            default -> 0;
        };
    }

    /**
     * Сколько очков ветка уже заработала: неистраченные плюс купленные узлы.
     *
     * <p>Раньше окно показывало «ступень» ветки, а она росла только от
     * покупок и упиралась в 3, хотя узлов пять. Из-за этого три заработанных
     * очка всё ещё рисовали «первый уровень». Считаем именно заработанное:
     * так шкала из пяти делений честно показывает прогресс, а стартовый
     * «build.oak_log» (он выдаётся бесплатно) не считается покупкой.
     */
    public static int заработано(String ветка) {
        if (!BranchPoints.своя(ветка)) {
            return 0;
        }
        int куплено = 0;
        for (String ключ : WorldSkills.get().открытые) {
            if (!ключ.startsWith(ветка + ".")) {
                continue;
            }
            if ("build".equals(ветка) && "build.oak_log".equals(ключ)) {
                continue;
            }
            ++куплено;
        }
        return BranchPoints.очки(ветка) + куплено;
    }

    /** У ветки куплены все пять узлов — очки ей больше не нужны. */
    public static boolean всёКуплено(String ветка) {
        int куплено = 0;
        for (String ключ : WorldSkills.get().открытые) {
            if (ключ.startsWith(ветка + ".")) {
                ++куплено;
            }
        }
        return куплено >= 5;
    }

    /** Сбрасывает очки законченной ветки, чтобы не висели «лишние». */
    public static void подрезать(String ветка) {
        WorldSkills п = WorldSkills.get();
        switch (ветка) {
            case "garden" -> п.очкиСада = 0;
            case "herd" -> п.очкиСтада = 0;
            case "friend" -> п.очкиДружбы = 0;
            case "build" -> п.очкиСтройки = 0;
            default -> {
                return;
            }
        }
        п.изменено();
    }

    public static void заработать(String ветка, int сколько) {
        if (сколько <= 0 || !BranchPoints.своя(ветка)) {
            return;
        }
        // Когда все узлы ветки куплены, очки больше не нужны. Раньше они
        // продолжали копиться, и в окне висели «лишние очки», которые некуда
        // потратить (issue #29).
        if (BranchPoints.всёКуплено(ветка)) {
            BranchPoints.подрезать(ветка);
            return;
        }
        WorldSkills п = WorldSkills.get();
        switch (ветка) {
            case "garden" -> п.очкиСада += сколько;
            case "herd" -> п.очкиСтада += сколько;
            case "friend" -> п.очкиДружбы += сколько;
            case "build" -> п.очкиСтройки += сколько;
            default -> {
                return;
            }
        }
        п.изменено();
    }

    /**
     * Начисляет очко и, если рядом есть игрок, один раз в минуту говорит об
     * этом вслух. Раньше зелёное сообщение и звук были только у ветки
     * «Боря», поэтому очки сада/стада/дружбы/стройки появлялись молча.
     */
    public static void заработать(BoryaEntity who, String ветка, int сколько) {
        int было = BranchPoints.очки(ветка);
        BranchPoints.заработать(ветка, сколько);
        if (who == null || BranchPoints.очки(ветка) <= было) {
            return;
        }
        BranchPoints.оповестить(who, ветка);
    }

    private static void оповестить(BoryaEntity who, String ветка) {
        World world = who.getWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)world;
        long сейчас = мир.getTime();
        Long было = ОПОВЕЩЕНО.get(ветка);
        if (было != null && сейчас - было < ОПОВЕЩАТЬ_НЕ_ЧАЩЕ) {
            return;
        }
        if (мир.getPlayers().stream().noneMatch(игрок -> (double)игрок.distanceTo((Entity)who) <= 32.0)) {
            return;
        }
        ОПОВЕЩЕНО.put(ветка, сейчас);
        String имя = BranchPoints.название(ветка);
        мир.spawnParticles((ParticleEffect)ParticleTypes.HAPPY_VILLAGER, who.getX(), who.getY() + 1.0, who.getZ(), 24, 0.5, 0.8, 0.5, 0.05);
        McFriend.LOGGER.info("Боря: новое очко ветки «{}», неистрачено {}", имя, BranchPoints.очки(ветка));
        for (PlayerEntity игрок : мир.getPlayers()) {
            if (!((double)игрок.distanceTo((Entity)who) <= 32.0)) {
                continue;
            }
            игрок.sendMessage(Text.translatable("mcfriend.branch.point", Text.literal(net.donila.friend.talk.Язык.т(имя))), true);
            игрок.playSoundToPlayer(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 0.9f, 1.1f);
            игрок.playSoundToPlayer((SoundEvent)SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), SoundCategory.PLAYERS, 0.7f, 1.2f);
            игрок.sendMessage(Text.translatable("mcfriend.branch.point_chat", Text.literal(net.donila.friend.talk.Язык.т(имя)), Text.keybind("key.mcfriend.skills")).formatted(Formatting.GREEN), false);
        }
    }

    public static boolean доступен(String ветка, String id) {
        return BranchPoints.своя(ветка) && !OpenSkills.открыт(ветка, id);
    }

    /**
     * Узел доступен, если не куплен и (когда указан) предыдущий узел ветки уже
     * куплен. Раньше можно было купить пятый узел первым, а эффекты четвёртого
     * и пятого узлов при этом всё равно применялись.
     */
    public static boolean доступен(String ветка, String id, String предыдущий) {
        // Предыдущий узел определяет сервер по своей таблице цепочек, а не
        // слово клиента: раньше клиент слал «предыдущего нет» и покупал
        // последний узел первым. Аргумент оставлен для совместимости вызовов.
        return BranchPoints.доступен(ветка, id) && ЦепочкиУзлов.можноКупить(ветка, id);
    }

    public static synchronized boolean взять(String ветка, String id) {
        return BranchPoints.взять(ветка, id, null);
    }

    public static synchronized boolean взять(String ветка, String id, String предыдущий) {
        if (!BranchPoints.доступен(ветка, id, предыдущий) || BranchPoints.очки(ветка) <= 0) {
            return false;
        }
        WorldSkills п = WorldSkills.get();
        switch (ветка) {
            case "garden" -> --п.очкиСада;
            case "herd" -> --п.очкиСтада;
            case "friend" -> --п.очкиДружбы;
            case "build" -> --п.очкиСтройки;
            default -> {
                return false;
            }
        }
        OpenSkills.открыть(ветка, id);
        // Покупка узла повышает этап ветки (всего три этапа).
        SkillTiers.повысить(ветка);
        п.изменено();
        McFriend.LOGGER.info("Боря: прокачка {}.{} взята за очко этой ветки", ветка, id);
        WorldSkills.наСервер("branch.take", ветка, id, предыдущий);
        return true;
    }
}
