/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.Появление;
import net.donila.friend.task.Burrow;
import net.donila.friend.task.Spots;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.RegistryEntryReferenceArgumentType;
import net.minecraft.command.suggestion.SuggestionProviders;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.command.SummonCommand;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockView;

public final class BoryaCommand {
    private static final int ДАЛЬ_НЕ_БОЛЬШЕ = 64;
    private static final int ПО_ВЫСОТЕ = 12;
    private static final float РАЗБРОС_ГРАДУСОВ = 30.0f;
    private static final int РАЗБРОС_БЛОКОВ = 3;
    private static final int ЖРЕБИЕВ = 24;
    private static final double НЕ_ВПЛОТНУЮ = 1.5;
    private static final boolean ДЛЯ_РЕБЯТ = BoryaCommand.class.getResource("/mcfriend-dlya-rebyat.txt") != null;

    private BoryaCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> {
            dispatcher.register(BoryaCommand.дерево("borya", true, registry));
            dispatcher.register(BoryaCommand.дерево("боря", false, registry));
        });
    }

    private static LiteralArgumentBuilder<ServerCommandSource> дерево(String корень, boolean english, CommandRegistryAccess registry) {
        String вернуть = english ? "return" : "верни";
        String проснуться = english ? "wakeup" : "очнись";
        String мобы = english ? "mob" : "моб";
        String сущность = english ? "entity" : "кто";
        String блоки = english ? "blocks" : "блоков";
        String дом = english ? "home" : "дома";
        return CommandManager.literal(корень)
            .then(CommandManager.literal(вернуть).executes(c -> BoryaCommand.верни(c.getSource())))
            .then(CommandManager.literal(проснуться)
                .requires(кто -> ДЛЯ_РЕБЯТ || кто.hasPermissionLevel(2))
                .executes(c -> BoryaCommand.очнись(c.getSource())))
            .then(CommandManager.literal(мобы)
                .requires(кто -> кто.hasPermissionLevel(2))
                .then(BoryaCommand.места(CommandManager.argument(сущность, (ArgumentType)RegistryEntryReferenceArgumentType.registryEntry((CommandRegistryAccess)registry, (RegistryKey)RegistryKeys.ENTITY_TYPE)).suggests(SuggestionProviders.SUMMONABLE_ENTITIES), false, english)
                    .then(BoryaCommand.слово(дом, false, Где.ДОМА, english)))
                .then(BoryaCommand.места(CommandManager.argument(блоки, (ArgumentType)IntegerArgumentType.integer(1, 64)), true, english)));
    }

    private static <T extends ArgumentBuilder<ServerCommandSource, T>> T места(T узел, boolean сЧислом, boolean english) {
        String helmet = english ? "helmet" : "шлем";
        String behind = english ? "behind" : "сзади";
        String opposite = english ? "opposite" : "от";
        String you = english ? "you" : "тебя";
        String behindPrefix = english ? "behind" : "за";
        String behindSuffix = english ? "you" : "тобой";
        String near = english ? "near" : "у";
        return (T)узел
            .executes(c -> BoryaCommand.моб((CommandContext<ServerCommandSource>)c, сЧислом, Где.ПЕРЕД, false, english))
            .then(CommandManager.literal(helmet).executes(c -> BoryaCommand.моб((CommandContext<ServerCommandSource>)c, сЧислом, Где.ПЕРЕД, true, english)))
            .then(BoryaCommand.слово(behind, сЧислом, Где.СЗАДИ, english))
            .then(CommandManager.literal(opposite).then(BoryaCommand.слово(you, сЧислом, Где.ОТ_ТЕБЯ, english)))
            .then(CommandManager.literal(behindPrefix).then(BoryaCommand.слово(behindSuffix, сЧислом, Где.ЗА_ТОБОЙ, english)))
            .then(CommandManager.literal(near).then(BoryaCommand.слово(you, сЧислом, Где.У_ТЕБЯ, english)));
    }

    private static LiteralArgumentBuilder<ServerCommandSource> слово(String слово, boolean сЧислом, Где где, boolean english) {
        return (LiteralArgumentBuilder)((LiteralArgumentBuilder)CommandManager.literal((String)слово)
            .executes(c -> BoryaCommand.моб((CommandContext<ServerCommandSource>)c, сЧислом, где, false, english)))
            .then(CommandManager.literal(english ? "helmet" : "шлем")
                .executes(c -> BoryaCommand.моб((CommandContext<ServerCommandSource>)c, сЧислом, где, true, english)));
    }

    /** `/боря верни` — вернуть Борю, если он ушёл навсегда из-за заложенного прохода. */
    private static int верни(ServerCommandSource откуда) {
        ServerPlayerEntity игрок = откуда.getPlayer();
        if (игрок == null) {
            откуда.sendError(Text.literal("Позвать Борю может только игрок."));
            return 0;
        }
        BoryaEntity боря = Появление.вернуть(игрок);
        if (боря == null) {
            откуда.sendError(Text.literal("Боря не смог появиться: попробуй в верхнем мире, не в аду и не в Краю."));
            return 0;
        }
        откуда.sendFeedback(() -> Text.literal("Боря вернулся."), false);
        return 1;
    }

    private static int очнись(ServerCommandSource откуда) {
        int сколько = 0;
        for (ServerWorld мир : откуда.getServer().getWorlds()) {
            for (BoryaEntity боря : мир.getEntitiesByType(ModEntities.BORYA, BoryaEntity::погиб)) {
                боря.очнуться();
                ++сколько;
            }
        }
        int всего = сколько;
        откуда.sendFeedback(() -> Text.literal((String)(всего == 0 ? "Боря и так в сознании" : "Боря очнулся")), false);
        return всего;
    }

    private static int моб(CommandContext<ServerCommandSource> c, boolean сЧислом, Где где, boolean шлем, boolean english) throws CommandSyntaxException {
        boolean вШлеме;
        BlockPos ноги;
        ServerCommandSource откуда = (ServerCommandSource)c.getSource();
        RegistryEntry.Reference кто = RegistryEntryReferenceArgumentType.getSummonableEntityType(c, english ? "entity" : "кто");
        int блоков = сЧислом ? IntegerArgumentType.getInteger(c, english ? "blocks" : "блоков") : где.даль;
        ServerWorld мир = откуда.getWorld();
        Vec3d я = откуда.getPosition();
        BoryaEntity боря = null;
        for (BoryaEntity любой : мир.getEntitiesByType(ModEntities.BORYA, всякий -> true)) {
            if (боря != null && !(любой.squaredDistanceTo(я) < боря.squaredDistanceTo(я))) continue;
            боря = любой;
        }
        if (боря == null) {
            откуда.sendError((Text)Text.literal((String)"Бори в этом мире нет"));
            return 0;
        }
        if (где == Где.ДОМА && боря.дом().дом() == null) {
            откуда.sendError((Text)Text.literal((String)"У Бори нет дома"));
            return 0;
        }
        double рост = ((EntityType)кто.value()).getDimensions().height();
        Random жребий = мир.getRandom();
        BlockPos blockPos = ноги = где == Где.ДОМА ? BoryaCommand.вДоме(мир, боря, рост, жребий) : BoryaCommand.снаружи(откуда, боря, где, блоков, рост, жребий);
        if (ноги == null) {
            откуда.sendError((Text)Text.literal((String)(где == Где.ДОМА ? "В доме Бори негде встать" : "Там негде встать: поверни Борю или поставь ближе")));
            return 0;
        }
        Entity моб = SummonCommand.summon((ServerCommandSource)откуда, (RegistryEntry.Reference)кто, (Vec3d)Vec3d.ofBottomCenter((Vec3i)ноги), (NbtCompound)new NbtCompound(), (boolean)true);
        boolean bl = вШлеме = шлем && моб instanceof MobEntity;
        if (вШлеме) {
            ItemStack каска = new ItemStack((ItemConvertible)Items.LEATHER_HELMET);
            каска.set(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(false));
            ((MobEntity)моб).equipStack(EquipmentSlot.HEAD, каска);
            ((MobEntity)моб).setEquipmentDropChance(EquipmentSlot.HEAD, 0.0f);
        }
        Vec3d от = где.отТебя() ? я : боря.getPos();
        long вышло = Math.round(Math.hypot(моб.getX() - от.x, моб.getZ() - от.z));
        String сказать = (String)(где == Где.ДОМА ? ", " : ", " + вышло + " бл. ") + где.словами + (вШлеме ? ", в шлеме" : "");
        откуда.sendFeedback(() -> Text.literal((String)"Поставил: ").append(моб.getDisplayName()).append(сказать), false);
        return 1;
    }

    private static BlockPos снаружи(ServerCommandSource откуда, BoryaEntity боря, Где где, int блоков, double рост, Random жребий) {
        ServerWorld мир = откуда.getWorld();
        Vec3d я = откуда.getPosition();
        Vec3d середина = где.отТебя() ? я : боря.getPos();
        float курс = switch (где.ordinal()) {
            case 1 -> боря.bodyYaw + 180.0f;
            case 2 -> {
                if (Math.hypot(боря.getX() - я.x, боря.getZ() - я.z) < 0.5) {
                    yield боря.bodyYaw;
                }
                yield (float)Math.toDegrees(Math.atan2(-(боря.getX() - я.x), боря.getZ() - я.z));
            }
            case 3 -> откуда.getRotation().y + 180.0f;
            case 4 -> жребий.nextFloat() * 360.0f;
            default -> боря.bodyYaw;
        };
        int разброс = Math.min(3, блоков / 3);
        for (int раз = 0; раз < 24; ++раз) {
            int даль;
            float угол = где == Где.У_ТЕБЯ ? жребий.nextFloat() * 360.0f : курс + (жребий.nextFloat() * 2.0f - 1.0f) * 30.0f;
            BlockPos ноги = BoryaCommand.встать(мир, середина, угол, даль = Math.max(1, блоков + жребий.nextInt(2 * разброс + 1) - разброс), рост);
            if (ноги == null || !BoryaCommand.неВплотную(ноги, боря, я)) continue;
            return ноги;
        }
        for (int даль = блоков - 1; даль >= Math.max(1, (блоков + 1) / 2); --даль) {
            BlockPos ноги = BoryaCommand.встать(мир, середина, курс, даль, рост);
            if (ноги == null || !BoryaCommand.неВплотную(ноги, боря, я)) continue;
            return ноги;
        }
        return null;
    }

    private static BlockPos встать(ServerWorld мир, Vec3d середина, float курс, int даль, double рост) {
        float угол = курс * ((float)Math.PI / 180);
        return Spots.ground((BlockView)мир, MathHelper.floor((double)(середина.x - (double)(MathHelper.sin((float)угол) * (float)даль))), MathHelper.floor((double)(середина.z + (double)(MathHelper.cos((float)угол) * (float)даль))), MathHelper.floor((double)середина.y), 12, 12, рост);
    }

    private static boolean неВплотную(BlockPos ноги, BoryaEntity боря, Vec3d я) {
        Vec3d тут = Vec3d.ofBottomCenter((Vec3i)ноги);
        return Math.hypot(тут.x - боря.getX(), тут.z - боря.getZ()) >= 1.5 && Math.hypot(тут.x - я.x, тут.z - я.z) >= 1.5;
    }

    private static BlockPos вДоме(ServerWorld мир, BoryaEntity боря, double рост, Random жребий) {
        ArrayList<BlockPos> места = new ArrayList<BlockPos>(Burrow.местаДома(боря, мир, Double.MAX_VALUE));
        места.removeIf(p -> Math.hypot((double)p.getX() + 0.5 - боря.getX(), (double)p.getZ() + 0.5 - боря.getZ()) < 1.5 || Spots.ground((BlockView)мир, p.getX(), p.getZ(), p.getY(), 0, 0, рост) == null);
        return места.isEmpty() ? null : (BlockPos)места.get(жребий.nextInt(места.size()));
    }

    private static enum Где {
        ПЕРЕД("перед Борей", 20),
        СЗАДИ("за спиной у Бори", 20),
        ОТ_ТЕБЯ("за Борей, с дальней от тебя стороны", 10),
        ЗА_ТОБОЙ("у тебя за спиной", 10),
        У_ТЕБЯ("рядом с тобой", 3),
        ДОМА("в доме Бори", 0);

        final String словами;
        final int даль;

        private Где(String словами, int даль) {
            this.словами = словами;
            this.даль = даль;
        }

        boolean отТебя() {
            return this == ЗА_ТОБОЙ || this == У_ТЕБЯ;
        }
    }
}

