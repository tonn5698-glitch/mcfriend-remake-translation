/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Comparator;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Появление;
import net.donila.friend.task.RecallText;
import net.donila.friend.talk.Talk;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class TalkCommand {
    private static final double NEAR = 32.0;

    private TalkCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            LiteralArgumentBuilder<ServerCommandSource> ответ = CommandManager.literal("answer")
                // Без аргументов — промолчать в текущем разговоре.
                .executes(c -> TalkCommand.новейший(c, -1));

            // Один аргумент — номер ответа в текущем разговоре.
            RequiredArgumentBuilder<ServerCommandSource, Integer> индекс =
                CommandManager.argument("index", (ArgumentType)IntegerArgumentType.integer(-1));
            индекс.executes(c -> TalkCommand.новейший(c, IntegerArgumentType.getInteger(c, "index")));
            ответ.then(индекс);

            // Старая форма с внутренним номером строки — для старых кнопок в чате.
            RequiredArgumentBuilder<ServerCommandSource, Long> строка =
                CommandManager.argument("line", (ArgumentType)LongArgumentType.longArg(1L));
            RequiredArgumentBuilder<ServerCommandSource, Integer> старыйИндекс =
                CommandManager.argument("index", (ArgumentType)IntegerArgumentType.integer(-1));
            старыйИндекс.executes(TalkCommand::answer);
            строка.then(старыйИндекс);
            ответ.then(строка);

            LiteralArgumentBuilder<ServerCommandSource> корень = CommandManager.literal("mcfriend");
            корень.then(ответ);
            корень.then(CommandManager.literal("talk").executes(TalkCommand::test));
            корень.then(CommandManager.literal("recall").executes(TalkCommand::recall));
            корень.then(CommandManager.literal("ve_day").executes(TalkCommand::recall));
            dispatcher.register(корень);
        });
    }

    private static int новейший(CommandContext<ServerCommandSource> context, int index) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        Talk.Reply reply = Talk.answerNewest(index, player);
        player.sendMessage(Text.literal(reply.taken() ? "→ " + reply.text() : "(" + reply.text() + ")").formatted(Formatting.GRAY));
        return reply.taken() ? 1 : 0;
    }

    private static int answer(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = ((ServerCommandSource)context.getSource()).getPlayerOrThrow();
        Talk.Reply reply = Talk.answer(LongArgumentType.getLong(context, (String)"line"), IntegerArgumentType.getInteger(context, (String)"index"), player);
        player.sendMessage((Text)Text.literal((String)(reply.taken() ? "→ " + reply.text() : "(" + reply.text() + ")")).formatted(Formatting.GRAY));
        return reply.taken() ? 1 : 0;
    }

    private static int recall(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
        BoryaEntity who = player.getServerWorld().getEntitiesByType(
            ModEntities.BORYA, one -> one.isAlive() && one.мой(player)
        ).stream().min(Comparator.comparingDouble(one -> one.squaredDistanceTo(player))).orElse(null);
        if (who == null) {
            who = Появление.вернуть(player);
            if (who == null) {
                player.sendMessage(RecallText.none(), false);
                return 0;
            }
            if (who.getWorld() != player.getWorld()) {
                player.sendMessage(RecallText.otherDimension(), false);
                return 0;
            }
        }
        if (who.isSleeping() || who.вОбмороке()) {
            player.sendMessage(RecallText.cant(), false);
            return 0;
        }
        who.tasks().recall(who, player);
        player.sendMessage(RecallText.started(), false);
        return 1;
    }

    private static int test(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        ServerPlayerEntity player = ((ServerCommandSource)context.getSource()).getPlayerOrThrow();
        BoryaEntity who = null;
        double best = 1024.0;
        for (BoryaEntity one : player.getServerWorld().getNonSpectatingEntities(BoryaEntity.class, player.getBoundingBox().expand(32.0))) {
            double distance = one.squaredDistanceTo((Entity)player);
            if (!(distance < best)) continue;
            best = distance;
            who = one;
        }
        if (who == null) {
            player.sendMessage((Text)Text.literal((String)"(Бори рядом нет)").formatted(Formatting.GRAY));
            return 0;
        }
        BoryaEntity speaker = who;
        Talk.Line line = Talk.begin(speaker, player, "проверка", "Проверка разговора. Выбери ответ или промолчи.", List.of("да", "нет", "не знаю"), true, 20, speaker.switched("говорить через ЛЛМ"), null);
        line.then = answer -> player.sendMessage((Text)Text.literal((String)("<" + speaker.getName().getString() + "> понял: «" + answer + "»")));
        return 1;
    }
}

