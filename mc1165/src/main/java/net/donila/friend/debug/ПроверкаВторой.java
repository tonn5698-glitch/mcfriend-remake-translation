/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.box.Box;
import net.donila.friend.debug.Проверка;
import net.donila.friend.debug.ПроверкаГолод;
import net.donila.friend.debug.ПроверкаДвенадцатое;
import net.donila.friend.debug.ПроверкаКирки;
import net.donila.friend.debug.ПроверкаПостройки;
import net.donila.friend.debug.ПроверкаСам;
import net.donila.friend.debug.ПроверкаШахта;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.skills.BoryaProgress;
import net.donila.friend.task.Task;
import net.donila.friend.task.Блоки;
import net.donila.friend.task.Замурован;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIntArray;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class ПроверкаВторой {
    private static final BlockPos ДОМИК = new BlockPos(4423, 0, -3103);
    private static final BlockPos ПЕЩЕРА = new BlockPos(4373, 58, -3113);
    private static final int ЗАБОР = 16;
    public static final List<Проверка.Пункт> ПУНКТЫ = ПроверкаВторой.вместе(ПроверкаВторой.вместе(ПроверкаВторой.вместе(ПроверкаВторой.вместе(ПроверкаВторой.вместе(ПроверкаСам.ПУНКТЫ, ПроверкаПостройки.ПУНКТЫ), ПроверкаШахта.ПУНКТЫ), ПроверкаДвенадцатое.ПУНКТЫ), ПроверкаКирки.ПУНКТЫ), List.of(new Проверка.Пункт("Блоки: уходит копать", "Ты у домика, Боря рядом. У него 10 блоков земли. Открой окно на H и смотри.", "Говорит, что уходит за землёй, и идёт дальше 32 блоков от домика. Копает в одном месте ровной ямой, не глубже двух блоков. В окне: «Копает себе землю» и «Ему нужно: Блоки» с полоской, она растёт. Набрал два стака: строка «Ему нужно» пропала.", с -> ПроверкаВторой.уДомика(с).через(1, б -> {
        ПроверкаВторой.блоки(б, 10);
        ПроверкаВторой.сундук(б, 0);
    })), new Проверка.Пункт("Блоки: берёт из сундука", "Ты у домика, Боря рядом. У него 40 блоков земли, в сундуке в домике 100. Смотри.", "Идёт в домик к сундуку, открывает, молча берёт землю, сколько не хватает до двух стаков (в сундуке остаётся 12). В окне на H: «Берёт блоки из сундука».", с -> ПроверкаВторой.уДомика(с).через(1, б -> {
        ПроверкаВторой.блоки(б, 40);
        ПроверкаВторой.сундук(б, 100);
    })), new Проверка.Пункт("Блоки: кидаешь землю", "У Бори 40 блоков земли, у тебя 4 стака. Кидай ему по стаку (Q), каждый раз дождись, пока подберёт. Смотри на его лицо.", "На первый и второй стак говорит спасибо и радуется. На третий молчит: ячейки уже полные. На четвёртый говорит, что блоков у него и так много, и смотрит вопросительно. Расширенных зрачков нет.", с -> ПроверкаГолод.голодный(с, 10.0, б -> {
        ПроверкаВторой.блоки(б, 40);
        ПроверкаВторой.тебе(б, new ItemStack((ItemConvertible)Items.DIRT, 64), 4);
    })), new Проверка.Пункт("Блоки: копает рядом в походе", "Дома нет, у Бори 5 блоков. Стой на месте и смотри. Когда начнёт копать, отойди шагов на десять.", "Через пару секунд говорит, что накопает земли, и копает рядом с тобой, от тебя не отходит, у тебя под ногами не копает. Ты отошёл: бросает копать, просит подождать и идёт за тобой.", с -> ПроверкаГолод.голодный(с, 10.0, б -> ПроверкаВторой.блоки(б, 5))), new Проверка.Пункт("Блоки: лишнее в сундук", "Ты у домика, Боря рядом. У него два стака земли в ячейке блоков и ещё целый стак в мешке, сундук в домике пустой. Открой окно на H и смотри.", "Идёт в домик к сундуку и молча кладёт туда лишний стак. В окне на H: «Кладёт лишние блоки в сундук» со значком сундука. Лишнего меньше стака к сундуку не носит, держит при себе.", с -> ПроверкаВторой.уДомика(с).через(1, б -> {
        ПроверкаВторой.блоки(б, 192);
        ПроверкаВторой.сундук(б, 0);
    })), new Проверка.Пункт("Блоки: копать негде", "Вокруг домика стеклянный забор: за ним Боре земли не достать, будто кругом вода. У Бори 5 блоков, у тебя стак земли. Стой рядом и смотри. Когда попросит, кинь ему землю (Q).", "Через пару секунд прямо просит у тебя землю. Больше не просит. Кинул: говорит спасибо. Забор пропадёт сам через 3 минуты.", с -> ПроверкаВторой.уДомика(с).через(1, б -> {
        ПроверкаВторой.блоки(б, 5);
        ПроверкаВторой.забор(б);
        ПроверкаВторой.тебе(б, new ItemStack((ItemConvertible)Items.DIRT, 64), 1);
        Проверка.через(3600, ПроверкаВторой::безЗабора);
    })), new Проверка.Пункт("Блоки: дом подрос", "Ты у домика, Боря рядом. У него 10 блоков. Он помнит своё старое место копать в 20 блоках от домика: будто ты пристроил к дому, и место оказалось близко. Смотри.", "Уходя, говорит, что место теперь у дома и копать будет дальше. Старое место не трогает: копает дальше 32 блоков от домика.", с -> ПроверкаВторой.уДомика(с).через(1, б -> {
        ПроверкаВторой.блоки(б, 10);
        ПроверкаВторой.сундук(б, 0);
        ПроверкаВторой.староеМесто(б);
    })), new Проверка.Пункт("Блоки: отпустил вдали от дома", "Ты у домика, у Бори 10 блоков, он уйдёт копать. Когда начнёт копать, нажми R, «Иди за мной». Уведи его от домика блоков на 50 и встань: он начнёт копать рядом с тобой. Тогда нажми R, «Можешь не ходить за мной», и уходи от него, хоть на 50 блоков.", "Бросает копать и идёт за тобой. Ты встал: копает рядом. Отпустил: копает там же, молча. Ты ушёл: «подожди» не говорит, за тобой не бежит, копает дальше, пока не наберёт два стака.", с -> ПроверкаВторой.уДомика(с).через(1, б -> {
        ПроверкаВторой.блоки(б, 10);
        ПроверкаВторой.сундук(б, 0);
    })), new Проверка.Пункт("Блоки: враг, пока копает", "Ты у домика, у Бори 10 блоков, он уйдёт копать. Смотри: когда начнёт копать, рядом с ним появится кадавр.", "Бросает копать и ведёт себя с врагом, как всегда (без навыка драки прячется или бежит к тебе). Кадавр пропадёт через 20 секунд: возвращается на то же место и докапывает.", с -> ПроверкаВторой.уДомика(с).через(1, б -> {
        ПроверкаВторой.блоки(б, 10);
        ПроверкаВторой.сундук(б, 0);
    }).когда(ПроверкаВторой::копает, ПроверкаВторой::кадавр)), new Проверка.Пункт("Блоки: ночь", "Ты у домика, в домике кровати. У Бори 10 блоков, скоро вечер. Он уйдёт копать. Когда стемнеет, ложись в свою кровать (левая).", "На закате бросает копать и идёт домой, ночью ложится в свою кровать. Утром возвращается на своё место и докапывает до двух стаков.", с -> ПроверкаВторой.уДомика(с.домик(ДОМИК).кровати(), false).через(1, б -> {
        ПроверкаВторой.блоки(б, 10);
        ПроверкаВторой.сундук(б, 0);
        int y = б.getEntityWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, ДОМИК.getX() - 1, ДОМИК.getZ() + 4);
        б.requestTeleport((double)(ДОМИК.getX() - 1) + 0.5, y, (double)(ДОМИК.getZ() + 4) + 0.5);
        б.getEntityWorld().getServer().getOverworld().setTimeOfDay(106700L);
        BoryaProgress.часыСдвинули(б.getEntityWorld().getServer().getOverworld());
    })), new Проверка.Пункт("Блоки: ждёт у входа в шахту", "Ты у входа в пещеру, вход на запад. Дома нет, у Бори 5 блоков. Спустись в пещеру шагов на 32 и побудь внизу минуты две. Открой окно на H и смотри, что он делает.", "Вниз за тобой не идёт. Находит землю у входа или подальше и копает ямой, как на своём месте: в окне «Копает себе землю», полоска «Ему нужно: Блоки» растёт. Поднялся: бросает копать и идёт к тебе.", с -> с.наМесте(ПЕЩЕРА, 90.0f).через(1, б -> {
        ПроверкаГолод.сытость(б, 10.0);
        ПроверкаВторой.блоки(б, 5);
    })), new Проверка.Пункт("Нора: прячется от кадавров", "День, ровное поле, дома рядом нет. Боря в 40 блоках перед тобой, у него два стака земли, к нему идут три кадавра. Ближе 32 блоков к нему не подходи, иначе он побежит к тебе. Открой окно на H и смотри.", "Окапывается землёй в коробку. Внутри сидит в приседе, голова смотрит то вправо, то влево, по 2–5 секунд, иногда чуть вверх. Лицо испуганное, пока сидит. Через полторы минуты кадавры пропадут, и он вылезет.", ПроверкаВторой::нораОтКадавров)));
    static final List<Проверка.ВКруге> СЕЙЧАС = List.of(new Проверка.ВКруге("СШ1", "Сам в шахту: первый поход"), new Проверка.ВКруге("СШ2", "Сам в шахту: второй поход"), new Проверка.ВКруге("СШ3", "Сам в шахту: зовёшь посреди похода"), new Проверка.ВКруге("СШ4", "Сам в шахту: ты пришёл и уходишь"), new Проверка.ВКруге("СШ5", "Сам в шахту: тебя нет рядом"), new Проверка.ВКруге("СШ6", "Сам в шахту: вышел из мира посреди похода"), new Проверка.ВКруге("СШ7", "Сам в шахту: дождь"), new Проверка.ВКруге("СШ8", "Сам в шахту: нет кирки"), new Проверка.ВКруге("СШ9", "Сам в шахту: навыка нет"), new Проверка.ВКруге("СШ10", "Сам в шахту: ночью"), new Проверка.ВКруге("СШ12", "Кирки: уголь высоко"), new Проверка.ВКруге("СШ13", "Сам в шахту: жила под лестницей"));
    private static final int НОРА_X = 4500;
    private static final int НОРА_Z = -3400;
    private static final int НОРА_ТЫ = 40;
    private static final int НОРА_КАДАВРЫ = 1800;

    private ПроверкаВторой() {
    }

    private static List<Проверка.Пункт> вместе(List<Проверка.Пункт> ещё, List<Проверка.Пункт> свои) {
        ArrayList<Проверка.Пункт> все = new ArrayList<Проверка.Пункт>(свои);
        все.addAll(ещё);
        return List.copyOf(все);
    }

    private static Проверка.Сцена уДомика(Проверка.Сцена с) {
        return ПроверкаВторой.уДомика(с, true);
    }

    private static Проверка.Сцена уДомика(Проверка.Сцена с, boolean строить) {
        ПроверкаВторой.безЗабора((Entity)с.ты);
        Проверка.Сцена сДомом = строить ? с.домик(ДОМИК) : с;
        return сДомом.поле(ДОМИК.getX() + 1, ДОМИК.getZ() + 4, 2).через(1, б -> ПроверкаГолод.сытость(б, 10.0));
    }

    static void блоки(BoryaEntity б, int сколько) {
        int n;
        б.meters().set("энергия", 10.0);
        Inventory м = б.bag();
        for (int i = 0; i < м.size(); ++i) {
            if (!м.getStack(i).isOf(Items.DIRT) && !м.getStack(i).isOf(Items.COBBLESTONE)) continue;
            м.setStack(i, ItemStack.EMPTY);
        }
        int[] куда = new int[]{35, 36, 0, 1, 2, 3};
        for (int i = 0; i < куда.length && сколько > 0; сколько -= n, ++i) {
            n = Math.min(64, сколько);
            м.setStack(куда[i], new ItemStack((ItemConvertible)Items.DIRT, n));
        }
    }

    private static void сундук(BoryaEntity б, int земли) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        HomeMemory.Дом дом = б.дом().дом();
        if (дом == null) {
            return;
        }
        BlockPos где = new BlockPos(ДОМИК.getX() + 1, дом.низ(), ДОМИК.getZ() - 1);
        мир.setBlockState(где, Blocks.CHEST.getDefaultState(), 3);
        Inventory ящик = Box.at((World)мир, где);
        if (ящик == null) {
            return;
        }
        ящик.clear();
        int i = 0;
        while (земли > 0) {
            int n = Math.min(64, земли);
            ящик.setStack(i, new ItemStack((ItemConvertible)Items.DIRT, n));
            земли -= n;
            ++i;
        }
    }

    private static void тебе(BoryaEntity б, ItemStack что, int раз) {
        PlayerEntity ты = б.getEntityWorld().getClosestPlayer((Entity)б, 32.0);
        for (int i = 0; ты != null && i < раз; ++i) {
            ты.getInventory().insertStack(что.copy());
        }
    }

    private static void забор(BoryaEntity б) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        for (BlockPos к : ПроверкаВторой.столбыЗабора()) {
            int y = мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, к.getX(), к.getZ());
            for (int h = 0; h < 3; ++h) {
                мир.setBlockState(new BlockPos(к.getX(), y + h, к.getZ()), Blocks.GLASS.getDefaultState(), 2);
            }
        }
    }

    private static void безЗабора(Entity кто) {
        World world = кто.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return;
        }
        ServerWorld мир = (ServerWorld)world;
        for (BlockPos к : ПроверкаВторой.столбыЗабора()) {
            BlockPos п;
            int y = мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, к.getX(), к.getZ());
            for (int h = y - 1; h >= y - 6 && мир.getBlockState(п = new BlockPos(к.getX(), h, к.getZ())).isOf(Blocks.GLASS); --h) {
                мир.setBlockState(п, Blocks.AIR.getDefaultState(), 2);
            }
        }
    }

    private static List<BlockPos> столбыЗабора() {
        ArrayList<BlockPos> столбы = new ArrayList<BlockPos>();
        for (int i = -16; i <= 16; ++i) {
            столбы.add(new BlockPos(ДОМИК.getX() + i, 0, ДОМИК.getZ() - 16));
            столбы.add(new BlockPos(ДОМИК.getX() + i, 0, ДОМИК.getZ() + 16));
            if (i == -16 || i == 16) continue;
            столбы.add(new BlockPos(ДОМИК.getX() - 16, 0, ДОМИК.getZ() + i));
            столбы.add(new BlockPos(ДОМИК.getX() + 16, 0, ДОМИК.getZ() + i));
        }
        return столбы;
    }

    private static void староеМесто(BoryaEntity б) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        int x = ДОМИК.getX() + 23;
        int z = ДОМИК.getZ();
        int n = 17;
        int[] верх = new int[n * n];
        for (int dx = -8; dx <= 8; ++dx) {
            for (int dz = -8; dz <= 8; ++dz) {
                верх[(dx + 8) * n + dz + 8] = мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz) - 1;
            }
        }
        NbtCompound т = new NbtCompound();
        т.putBoolean("БлокиНужда", true);
        т.putLong("БлокиМесто", new BlockPos(x, верх[8 * n + 8], z).asLong());
        т.put("БлокиВерх", (NbtElement)new NbtIntArray(верх));
        т.putInt("БлокиРадиус", 2);
        б.запасБлоков().прочитать(т);
    }

    private static boolean копает(BoryaEntity б) {
        Блоки д;
        Task task = б.tasks().current();
        return task instanceof Блоки && (д = (Блоки)task).doing().startsWith("копает ");
    }

    private static void кадавр(BoryaEntity б) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        HuskEntity кадавр = (HuskEntity)EntityType.HUSK.create((World)мир);
        if (кадавр == null) {
            return;
        }
        int x = б.getBlockX() + 6;
        int z = б.getBlockZ();
        кадавр.refreshPositionAndAngles((double)x + 0.5, (double)мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), (double)z + 0.5, 0.0f, 0.0f);
        кадавр.setTarget((LivingEntity)б);
        мир.spawnEntity((Entity)кадавр);
        Проверка.через(400, кто -> кадавр.discard());
    }

    private static void нораОтКадавров(Проверка.Сцена с) {
        с.поле(4500, -3400, 40).потом(б -> {
            Замурован.держать(б);
            int y = ПроверкаВторой.площадкаНоры(с);
            б.refreshPositionAndAngles(4460.5, y, -3399.5, 90.0f, 0.0f);
            б.setHeadYaw(90.0f);
            б.bodyYaw = 90.0f;
            б.addCommandTag("mcfriend.без_драки");
            ПроверкаГолод.сытость(б, 10.0);
            ПроверкаВторой.блоки(б, 128);
            for (int dz = -3; dz <= 3; dz += 3) {
                ПроверкаВторой.кадаврНаНего(б, -14, dz, 1800);
            }
        });
    }

    private static int площадкаНоры(Проверка.Сцена с) {
        int y = с.ты.getBlockY();
        for (int x = 4436; x <= 4504; ++x) {
            for (int z = -3410; z <= -3390; ++z) {
                int h;
                for (h = y - 4; h <= y - 2; ++h) {
                    с.мир.setBlockState(new BlockPos(x, h, z), Blocks.DIRT.getDefaultState(), 2);
                }
                с.мир.setBlockState(new BlockPos(x, y - 1, z), Blocks.GRASS_BLOCK.getDefaultState(), 2);
                for (h = y; h <= y + 16; ++h) {
                    с.мир.setBlockState(new BlockPos(x, h, z), Blocks.AIR.getDefaultState(), 2);
                }
            }
        }
        return y;
    }

    private static void кадаврНаНего(BoryaEntity б, int dx, int dz, int живёт) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        HuskEntity кадавр = (HuskEntity)EntityType.HUSK.create((World)мир);
        if (кадавр == null) {
            return;
        }
        int x = б.getBlockX() + dx;
        int z = б.getBlockZ() + dz;
        кадавр.refreshPositionAndAngles((double)x + 0.5, (double)мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z), (double)z + 0.5, -90.0f, 0.0f);
        кадавр.setPersistent();
        кадавр.setTarget((LivingEntity)б);
        мир.spawnEntity((Entity)кадавр);
        Проверка.через(живёт, кто -> кадавр.discard());
    }
}

