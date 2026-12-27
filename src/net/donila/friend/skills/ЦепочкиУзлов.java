package net.donila.friend.skills;

import java.util.Map;
import java.util.Set;

/**
 * Серверные цепочки узлов навыков: кто чей предыдущий. Раньше порядок
 * покупок проверял клиент (экран передавал «предыдущий» в пакете), и
 * мод-клиент мог купить последний узел первым. Здесь — те же цепочки,
 * выведенные из раскладок клиентских экранов (FightScreen/MineScreen:
 * нужен или тот же ряд на ступень ниже, ряды без связей — по спискам
 * БЕЗ_СВЯЗЕЙ в экранах; ветки сада/стада/дружбы/стройки — порядок ступеней
 * SkillBranches). При добавлении узла в экран — добавить и сюда.
 */
public final class ЦепочкиУзлов {
    private static final Map<String, String> ПРЕД = Map.ofEntries(
        Map.entry("fight:м2", "fight:м1"), Map.entry("fight:м3", "fight:м2"), Map.entry("fight:м4", "fight:м3"), Map.entry("fight:м5", "fight:м4"),
        Map.entry("fight:б2", "fight:б1"), Map.entry("fight:б3", "fight:б2"), Map.entry("fight:б4", "fight:б3"), Map.entry("fight:арбалет", "fight:лук"),
        Map.entry("fight:меткость", "fight:лук"), Map.entry("fight:размах", "fight:м1"), Map.entry("fight:булава", "fight:м5"), Map.entry("mine:к2", "mine:к1"),
        Map.entry("mine:к3", "mine:к2"), Map.entry("mine:к4", "mine:к3"), Map.entry("mine:к5", "mine:к4"), Map.entry("mine:сам", "mine:к3"),
        Map.entry("mine:удача2", "mine:удача1"), Map.entry("mine:удача3", "mine:удача2"), Map.entry("mine:удача4", "mine:удача3"), Map.entry("mine:находки", "mine:сам"),
        Map.entry("herd:wheat", "herd:wheat_seeds"), Map.entry("herd:carrot", "herd:wheat"), Map.entry("herd:golden_carrot", "herd:carrot"), Map.entry("herd:enchanted_golden_apple", "herd:golden_carrot"),
        Map.entry("garden:stone_hoe", "garden:wooden_hoe"), Map.entry("garden:iron_hoe", "garden:stone_hoe"), Map.entry("garden:diamond_hoe", "garden:iron_hoe"), Map.entry("garden:netherite_hoe", "garden:diamond_hoe"),
        Map.entry("friend:heart_2", "friend:heart_1"), Map.entry("friend:heart_3", "friend:heart_2"), Map.entry("friend:heart_4", "friend:heart_3"), Map.entry("friend:heart_5", "friend:heart_4"),
        Map.entry("build:bricks", "build:oak_log"), Map.entry("build:iron_pickaxe", "build:bricks"), Map.entry("build:chest", "build:iron_pickaxe"), Map.entry("build:diamond_block", "build:chest")
    );
    private static final Set<String> ИЗВЕСТНЫ = Set.of(
        "fight:м1", "fight:м2", "fight:м3", "fight:м4", "fight:м5",
        "fight:б1", "fight:б2", "fight:б3", "fight:б4", "fight:лук",
        "fight:скелеты", "fight:крипер", "fight:арбалет", "fight:меткость", "fight:размах",
        "fight:щит", "fight:прыжок", "fight:булава", "mine:к1", "mine:к2",
        "mine:к3", "mine:к4", "mine:к5", "mine:сам", "mine:удача1",
        "mine:удача2", "mine:удача3", "mine:удача4", "mine:находки", "herd:wheat_seeds",
        "herd:wheat", "herd:carrot", "herd:golden_carrot", "herd:enchanted_golden_apple", "garden:wooden_hoe",
        "garden:stone_hoe", "garden:iron_hoe", "garden:diamond_hoe", "garden:netherite_hoe", "friend:heart_1",
        "friend:heart_2", "friend:heart_3", "friend:heart_4", "friend:heart_5", "build:oak_log",
        "build:bricks", "build:iron_pickaxe", "build:chest", "build:diamond_block"
    );

    private ЦепочкиУзлов() {
    }

    /** Предыдущий узел или null, если цепочки нет. Имени ветки не меняет. */
    public static String предок(String ветка, String id) {
        String п = ПРЕД.get(ветка + ":" + id);
        return п == null ? null : п.substring(ветка.length() + 1);
    }

    public static boolean известен(String ветка, String id) {
        return ИЗВЕСТНЫ.contains(ветка + ":" + id);
    }

    /** Можно ли купить узел сейчас: известен и предыдущий уже открыт. */
    public static boolean можноКупить(String ветка, String id) {
        if (!ЦепочкиУзлов.известен(ветка, id)) {
            return false;
        }
        String п = ЦепочкиУзлов.предок(ветка, id);
        return п == null || OpenSkills.открыт(ветка, п);
    }
}
