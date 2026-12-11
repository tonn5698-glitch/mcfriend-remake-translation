package net.donila.friend.talk;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Английские имена команд. Команды мода написаны по-русски (/боря очнись,
 * /навыки шахта уровень…); английскому игроку их не набрать. Здесь — копия
 * каждого русского дерева команд с английскими словами: те же права, те
 * же действия и аргументы. Русские команды остаются как были.
 *
 * <p>Вызывать после регистрации всех команд мода (тот же dispatcher).
 */
public final class КомандыEn {
    /** Слова команд. Корни без пары не копируются. */
    private static final Map<String, String> СЛОВА = Map.ofEntries(
        // корни
        Map.entry("боря", "borya"),
        Map.entry("навыки", "skills"),
        Map.entry("строй", "build"),
        Map.entry("баг", "bugreport"),
        Map.entry("отметка", "mark"),
        Map.entry("показать_навыки", "showskills"),
        Map.entry("ии", "ai"),
        // /боря
        Map.entry("очнись", "wake"),
        Map.entry("вопрос", "ask"),
        Map.entry("моб", "mob"),
        Map.entry("шлем", "helmet"),
        Map.entry("дома", "home"),
        Map.entry("верни", "return"),
        Map.entry("стоп", "stop"),
        // /навыки
        Map.entry("бой", "fight"),
        Map.entry("уровень", "level"),
        Map.entry("шахта", "mine"),
        Map.entry("опыт", "xp"),
        Map.entry("сброс", "reset"),
        Map.entry("сад", "garden"),
        Map.entry("садовничество", "gardening"),
        Map.entry("стадо", "herd"),
        Map.entry("животноводство", "husbandry"),
        Map.entry("дружба", "friendship"),
        Map.entry("стройка", "build"),
        Map.entry("строительство", "building"),
        // /строй
        Map.entry("дом", "house"),
        Map.entry("торг", "trade"),
        Map.entry("ферма", "farm"),
        Map.entry("фарма", "farm"),
        Map.entry("ферму", "farm"),
        // /ии
        Map.entry("адрес", "url"),
        Map.entry("ключ", "key"),
        Map.entry("модель", "model"),
        Map.entry("проверь", "test"));

    private КомандыEn() {
    }

    public static <S> void зеркала(CommandDispatcher<S> dispatcher) {
        List<CommandNode<S>> корни = new ArrayList<>(dispatcher.getRoot().getChildren());
        for (CommandNode<S> корень : корни) {
            if (!(корень instanceof LiteralCommandNode<S> лит)) {
                continue;
            }
            String en = СЛОВА.get(лит.getLiteral());
            if (en == null) {
                continue;
            }
            // Короткое имя занято другим модом — берём borya_<имя>.
            if (dispatcher.getRoot().getChild(en) != null && !en.equals("borya")) {
                en = "borya_" + en;
            }
            if (dispatcher.getRoot().getChild(en) != null) {
                continue;
            }
            dispatcher.register(КомандыEn.<S>литерал(лит, en));
        }
    }

    @SuppressWarnings("unchecked")
    private static <S> LiteralArgumentBuilder<S> литерал(LiteralCommandNode<S> узел, String имя) {
        LiteralArgumentBuilder<S> b = LiteralArgumentBuilder.<S>literal(имя)
            .requires(узел.getRequirement())
            .executes(узел.getCommand());
        if (узел.getRedirect() != null) {
            b.forward(узел.getRedirect(), узел.getRedirectModifier(), узел.isFork());
        }
        КомандыEn.дети(узел, b);
        return b;
    }

    private static <S, T extends ArgumentBuilder<S, T>> void дети(CommandNode<S> узел, ArgumentBuilder<S, T> b) {
        java.util.HashSet<String> было = new java.util.HashSet<>();
        for (CommandNode<S> ребёнок : узел.getChildren()) {
            if (ребёнок instanceof LiteralCommandNode<S> лит) {
                String en = СЛОВА.getOrDefault(лит.getLiteral(), лит.getLiteral());
                // ферма/фарма/ферму → одно «farm»: синонимы склеиваем
                if (!было.add(en)) {
                    continue;
                }
                b.then(КомандыEn.литерал(лит, en));
            } else if (ребёнок instanceof ArgumentCommandNode<S, ?> арг) {
                b.then(КомандыEn.аргумент(арг));
            }
        }
    }

    private static <S> ArgumentBuilder<S, ?> аргумент(ArgumentCommandNode<S, ?> узел) {
        // createBuilder копирует тип, права, подсказки, действие и redirect,
        // но не детей — их переносим сами (с переводом).
        var b = узел.createBuilder();
        КомандыEn.дети(узел, b);
        return b;
    }
}
