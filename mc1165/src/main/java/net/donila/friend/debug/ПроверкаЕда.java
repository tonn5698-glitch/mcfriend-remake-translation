/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.donila.friend.debug.ПроверкаГолод;
import net.donila.friend.debug.ПроверкаПодарки;
import net.donila.friend.entity.BoryaEntity;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

public final class ПроверкаЕда {
    private static final int МАЛЫЙ = 3;
    private static final int БОЛЬШОЙ = 6;
    static final List<Проверка.Пункт> П4 = List.of(new Проверка.Пункт("Еда: ты забрал его добычу", "Он голоден, корова стоит вплотную к тебе. Он её ударит, и она побежит: держись рядом с ней. Убил: сразу встань на мясо, чтобы подобрать его первым. Он попросит мясо назад: нажми R, «Нет». Потом R, «Попросить», «Найди еды». Потом открой колесо ещё раз и зайди в «Попросить».", "Мясо у тебя: сразу «это мой ужин!» или похожее. Хвастовства вроде «ха! быстрее надо было бегать.» нет. После «Нет» бурчит и злится. «Найди еды» первый раз: отказ вслух, про добычу. Второй раз кнопка серая: «Боря злится».", с -> ПроверкаГолод.голодный(с, 4.0, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.корова(б, 2, 0);
    })), new Проверка.Пункт("Еда: вернул добычу вместе с кожей", "Он голоден, корова стоит вплотную к тебе, у тебя в руке кусок кожи. Он её ударит, и она побежит: держись рядом с ней. Убил: сразу встань на мясо, чтобы подобрать его первым. Он попросит мясо назад: кинь ему кожу и сразу за ней мясо, без паузы (Q на коже, потом Q на мясе).", "Мясо засчитал: «спасибо! без обид.» или похожее, и ест его. Кожу молча оставил себе: «не съедобная» не говорит и обратно не кидает. «это моё мясо!» второй раз не говорит.", с -> ПроверкаГолод.голодный(с, 4.0, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.корова(б, 2, 0);
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.LEATHER));
    })));
    static final List<Проверка.Пункт> П5 = List.of(new Проверка.Пункт("Еда: рубит, проголодался, поел, доделывает", "У Бори каменный топор, перед тобой деревья. Нажми R, «Попросить», «Добудь дерева». Когда он нарубит пару брёвен, сцена сделает его очень голодным и пустит рядом двух коров.", "Бросает рубить, идёт к коровам, добывает и ест. Поев, возвращается к деревьям и рубит дальше, а потом несёт брёвна тебе.", с -> с.дерево(Проверка.РЯДОМ).дерево(Проверка.РЯДОМ_СОСЕД).встать(Проверка.РЯДОМ).через(1, б -> {
        ПроверкаПодарки.навык(5);
        ПроверкаПодарки.мешок(б, new ItemStack((ItemConvertible)Items.STONE_AXE));
        ПроверкаГолод.сытость(б, 8.0);
        б.addCommandTag("голод_без_жребия");
        ПроверкаГолод.безЗверей(б);
    }).когда(б -> ПроверкаЕда.брёвен(б) >= 2, б -> {
        ПроверкаГолод.сытость(б, 2.8);
        ПроверкаЕда.коровуРядом(б, 10, 0);
        ПроверкаЕда.коровуРядом(б, 10, 3);
        McFriend.LOGGER.info("ПРОВЕРКА | нарубил {} — голоден, две коровы рядом", ПроверкаЕда.брёвен(б));
    })));
    static final List<Проверка.Пункт> П6 = List.of(new Проверка.Пункт("Еда: Найди еды, корова в воде", "Он сыт. Ближняя корова посреди пруда, ещё четыре пасутся на суше дальше. Нажми R, «Попросить», «Найди еды». Стой и смотри.", "Идёт к корове в пруду, встаёт на берегу и пару секунд смотрит на неё. Не достать: фраза про корову в воде, и идёт к коровам на суше. Добывает их и приносит мясо тебе. У воды не стоит по 20 секунд и не говорит «убежал!».", с -> ПроверкаГолод.голодный(с, 8.0, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.пруд(б);
        ПроверкаЕда.коровуВПруд(б, 0);
        ПроверкаЕда.корова(б, -14, 6);
        ПроверкаЕда.корова(б, -16, 0);
        ПроверкаЕда.корова(б, -18, 4);
        ПроверкаЕда.корова(б, -13, 10);
    })));
    static final List<Проверка.Пункт> П7 = List.of(new Проверка.Пункт("Еда: дал яблоко вместо еды", "Он голоден, еды нет нигде. У тебя в ячейке золотое яблоко, в следующей хлеб. Он попросит еду: брось ему яблоко (Q). Когда он договорит, переключись на хлеб и брось хлеб.", "За яблоко: благодарит, бережёт его на крайний случай и в той же фразе просит обычной еды. Ждёт. За хлеб: спасибо, ест хлеб. Яблоко осталось у него в инвентаре.", с -> ПроверкаГолод.голодный(с, 4.0, б -> {
        б.addCommandTag("голод_без_обхода");
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.GOLDEN_APPLE), new ItemStack((ItemConvertible)Items.BREAD, 2));
    })));
    static final List<Проверка.Пункт> П8 = List.of(new Проверка.Пункт("Еда: корова далеко в воде", "Он голоден, еды нет. Единственная корова посреди большого пруда, с берега её не достать. Стой и смотри.", "Подходит к берегу и пару секунд смотрит на корову. Говорит про корову в воде и бросает её. Других зверей нет: идёт к тебе и просит еду.", с -> ПроверкаГолод.голодный(с, 4.0, б -> {
        б.addCommandTag("голод_без_обхода");
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.пруд(б);
        ПроверкаЕда.коровуВПруд(б, 0);
    })), new Проверка.Пункт("Еда: мясо в воде", "Он голоден, еды нет. Большой пруд, корова стоит в воде у самого берега, на мелком месте, её можно ударить с берега. Стой и смотри.", "Бьёт корову с берега. Мясо отплывает на середину пруда, до любого берега больше 4 блоков: к нему не летит. В воду не лезет: через 5 секунд говорит про мясо в воде и бросает его.", с -> ПроверкаГолод.голодный(с, 4.0, б -> {
        б.addCommandTag("голод_без_обхода");
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.пруд(б, 6);
        AnimalEntity корова = ПроверкаЕда.коровуНаМели(б, 6);
        Проверка.ждать(кто -> корова != null && !корова.isAlive(), кто -> ПроверкаЕда.отплыть(кто, корова.getPos(), 0.18, 60));
    })), new Проверка.Пункт("Еда: мясо в воде у берега", "Он голоден, еды нет. Корова стоит в воде у самого берега, на мелком месте. Убита: мясо отплывает от берега на пару блоков. Стой и смотри.", "Бьёт корову с берега. Мясо на воде в паре блоков от него само прилетает к нему, как когда он поднимает с земли, и он его ест. В воду не лезет, про мясо в воде не говорит.", с -> ПроверкаГолод.голодный(с, 4.0, б -> {
        б.addCommandTag("голод_без_обхода");
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.пруд(б, 3);
        AnimalEntity корова = ПроверкаЕда.коровуНаМели(б, 3);
        Проверка.ждать(кто -> корова != null && !корова.isAlive(), кто -> ПроверкаЕда.отплыть(кто, корова.getPos(), 0.04, 0));
    })));
    static final List<Проверка.Пункт> П9 = List.of(new Проверка.Пункт("Еда: Найди еды в дождь", "Идёт дождь, Боря сыт. Нажми R, «Попросить», «Найди еды». Потом открой колесо ещё раз и зайди в «Попросить». Через 30 секунд дождь кончится: открой колесо снова.", "Отказывается: в дождь не пойдёт, с прищуром и ворча. Сам потом за едой не идёт. В дождь кнопка серая: «Идёт дождь». Дождь кончился: кнопка снова обычная.", с -> ПроверкаГолод.голодный(с, 8.0, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.корова(б, -10, 2);
        ПроверкаЕда.корова(б, -12, -4);
        ПроверкаЕда.дождь(б, true);
        Проверка.через(600, кто -> ПроверкаЕда.дождь(кто, false));
    })), new Проверка.Пункт("Еда: Найди еды, уже ищет", "Он сыт, вокруг коровы. Нажми R, «Попросить», «Найди еды». Пока он охотится, открой колесо ещё раз и зайди в «Попросить».", "Пока он ищет еду, «Найди еды» серая: «Боря и так уже это делает». Принёс мясо: кнопка снова обычная.", с -> ПроверкаГолод.голодный(с, 8.0, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.корова(б, -10, 2);
        ПроверкаЕда.корова(б, -12, -4);
        ПроверкаЕда.корова(б, -14, 6);
        ПроверкаЕда.корова(б, -16, 0);
        ПроверкаЕда.корова(б, -18, 4);
    })));
    static final List<Проверка.Пункт> П10 = List.of(new Проверка.Пункт("Еда: дашь откусить, ты дал", "Он чуть голоден, своей еды нет. У тебя жареная свинина. Съешь кусок рядом с ним (держи ПКМ). Когда он попросит кусочек, брось ему свинину (Q), глядя на него.", "Просит кусочек. Кинул: сразу ест его и говорит спасибо, хотя свинина целиком в его полоску сытости не влезает.", с -> ПроверкаГолод.голодный(с, 6.5, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.COOKED_PORKCHOP, 4));
        ПроверкаЕда.голоденТы(с);
    })));
    static final List<Проверка.Пункт> П11 = List.of(new Проверка.Пункт("Еда: смотрит, как ты ешь", "Он чуть голоден, своей еды нет, он в 6 блоках от тебя. Съешь хлеб: держи ПКМ, пока не доешь, и сразу второй.", "Подходит к тебе и смотрит на тебя всё время, пока ты жуёшь: не отворачивается, не смотрит через плечо и под ноги. Просит кусочек.", с -> ПроверкаГолод.голодный(с, 6.0, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.BREAD, 3));
        ПроверкаЕда.голоденТы(с);
        б.requestTeleport(б.getX() - 3.0, б.getEntityWorld().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, б.getBlockX() - 3, б.getBlockZ()), б.getZ());
    })));
    static final List<Проверка.Пункт> П14 = List.of(new Проверка.Пункт("Еда: своя еда есть, ты ешь", "Он чуть голоден, у него в инвентаре 5 жареных говяжьих стейков. Съешь хлеб рядом с ним (держи ПКМ).", "Кусочек не просит и к тебе не подходит: своя еда есть. Глянет на звук и всё.", с -> ПроверкаГолод.голодный(с, 6.5, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack((ItemConvertible)Items.COOKED_BEEF, 5));
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.BREAD, 3));
        ПроверкаЕда.голоденТы(с);
    })));
    static final List<Проверка.Пункт> П18 = List.of(new Проверка.Пункт("Еда без просьбы: еды мало", "Он сыт и еду не просит, еды у него нет. У тебя жареная баранина. Брось её Боре (Q), глядя на него.", "Поднимает и говорит спасибо, например «спасибо! пригодится.».", с -> ПроверкаГолод.голодный(с, 9.5, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.COOKED_MUTTON, 3));
    })), new Проверка.Пункт("Еда без просьбы: еды полно", "Он сыт, у него в инвентаре 16 жареных стейков. У тебя хлеб. Брось его Боре (Q), глядя на него.", "Поднимает, спасибо не говорит, а говорит, что еды у него и так полно.", с -> ПроверкаГолод.голодный(с, 9.5, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack((ItemConvertible)Items.COOKED_BEEF, 16));
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.BREAD, 2));
    })), new Проверка.Пункт("Еда без просьбы: между", "Он сыт, у него в инвентаре 4 жареных стейка. У тебя хлеб. Брось его Боре (Q), глядя на него.", "Поднимает молча: еды у него не мало и не полно.", с -> ПроверкаГолод.голодный(с, 9.5, б -> {
        ПроверкаПодарки.мешок(б, new ItemStack((ItemConvertible)Items.COOKED_BEEF, 4));
        ПроверкаЕда.вРуку(с, new ItemStack((ItemConvertible)Items.BREAD, 2));
    })));
    static final List<Проверка.Пункт> П24 = List.of(new Проверка.Пункт("Еда: молчишь на просьбу", "Он голоден, еды нет нигде. Он попросит еду: ничего не делай и колесо не открывай. Жди минуту.", "Попросил. Через 10 секунд напоминает: «дай пожалуйста еды чувак» или похожее. Ещё через 30 секунд: «ну ладно...».", с -> ПроверкаГолод.голодный(с, 4.0, б -> {
        б.addCommandTag("голод_без_обхода");
        ПроверкаПодарки.мешок(б, new ItemStack[0]);
    })));
    static final List<Проверка.Пункт> П25 = List.of(new Проверка.Пункт("Еда: алмазный топор, Найди еды", "У Бори алмазный топор, навык топоров открыт. Открой колесо (R) и зайди в «Попросить».", "В «Попросить» есть «Найди еды», и «Добудь дерева» со своими 16, 32, 64. Раньше с таким топором «Найди еды» не было.", с -> ПроверкаГолод.голодный(с, 8.0, б -> {
        ПроверкаПодарки.навык(5);
        ПроверкаПодарки.мешок(б, new ItemStack((ItemConvertible)Items.DIAMOND_AXE));
    })));
    static final List<Проверка.Пункт> ПУНКТЫ = Stream.of(П4, П5, П6, П7, П8, П9, П10, П11, П14, П18, П24, П25).flatMap(Collection::stream).toList();

    private ПроверкаЕда() {
    }

    private static AnimalEntity корова(BoryaEntity б, int dx, int dz) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        int x = б.getBlockX() + dx;
        int z = б.getBlockZ() + dz;
        int y = мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
        return (AnimalEntity)EntityType.COW.spawn(мир, new BlockPos(x, y, z), SpawnReason.COMMAND);
    }

    private static void коровуРядом(BoryaEntity б, int даль, int сдвиг) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        for (int i = 0; i < 8; ++i) {
            int z;
            int y;
            double угол = (double)(i + сдвиг) * Math.PI / 4.0;
            int x = (int)Math.floor(б.getX() + Math.cos(угол) * (double)даль);
            BlockPos где = new BlockPos(x, y = мир.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z = (int)Math.floor(б.getZ() + Math.sin(угол) * (double)даль)), z);
            if (!мир.getFluidState(где).isEmpty() || !мир.getFluidState(где.down()).isEmpty() || !(Math.abs((double)y - б.getY()) <= 4.0)) continue;
            EntityType.COW.spawn(мир, где, SpawnReason.COMMAND);
            return;
        }
    }

    private static void пруд(BoryaEntity б) {
        ПроверкаЕда.пруд(б, 3);
    }

    private static void пруд(BoryaEntity б, int полу) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        int x0 = ПроверкаЕда.прудX(б);
        int z0 = б.getBlockZ();
        int y = б.getBlockY();
        for (int dx = -полу - 2; dx <= полу + 2; ++dx) {
            for (int dz = -полу - 2; dz <= полу + 2; ++dz) {
                boolean вода = Math.abs(dx) <= полу && Math.abs(dz) <= полу;
                for (int h = -3; h <= 6; ++h) {
                    BlockPos где = new BlockPos(x0 + dx, y + h, z0 + dz);
                    мир.setBlockState(где, (h >= 0 ? Blocks.AIR : (вода && h >= -2 ? Blocks.WATER : (h == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT))).getDefaultState(), 2);
                }
            }
        }
    }

    private static int прудX(BoryaEntity б) {
        return б.getBlockX() - 7;
    }

    private static AnimalEntity коровуВПруд(BoryaEntity б, int отКрая) {
        return ПроверкаЕда.стоитВВоде(б, new BlockPos(ПроверкаЕда.прудX(б) + отКрая, б.getBlockY() - 1, б.getBlockZ()));
    }

    private static AnimalEntity стоитВВоде(BoryaEntity б, BlockPos где) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        мир.setBlockState(где.down(), Blocks.DIRT.getDefaultState(), 2);
        AnimalEntity корова = (AnimalEntity)EntityType.COW.spawn(мир, где, SpawnReason.COMMAND);
        if (корова != null) {
            корова.setAiDisabled(true);
            корова.setPersistent();
        }
        return корова;
    }

    private static AnimalEntity коровуНаМели(BoryaEntity б, int полу) {
        return ПроверкаЕда.стоитВВоде(б, new BlockPos(ПроверкаЕда.прудX(б) + полу, б.getBlockY() - 1, б.getBlockZ()));
    }

    private static void отплыть(BoryaEntity б, Vec3d где, double скорость, int задержка) {
        for (ItemEntity e : б.getEntityWorld().getNonSpectatingEntities(ItemEntity.class, new Box(где, где).expand(2.5))) {
            e.setVelocity(-скорость, 0.12, 0.0);
            if (задержка <= 0) continue;
            e.setPickupDelay(задержка);
        }
        McFriend.LOGGER.info("ПРОВЕРКА | корова убита у берега — мясо отплывает от берега, толчок {}, не поднять {} тиков", скорость, задержка);
    }

    static void безПрудов(BoryaEntity б) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        int x0 = ПроверкаЕда.прудX(б);
        int z0 = б.getBlockZ();
        int y = б.getBlockY();
        int убрано = 0;
        for (int dx = -6; dx <= 6; ++dx) {
            for (int dz = -6; dz <= 6; ++dz) {
                for (int h = -2; h <= -1; ++h) {
                    BlockPos где = new BlockPos(x0 + dx, y + h, z0 + dz);
                    if (!мир.getBlockState(где).isOf(Blocks.WATER)) continue;
                    мир.setBlockState(где, (h == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).getDefaultState(), 2);
                    ++убрано;
                }
            }
        }
        if (убрано > 0) {
            McFriend.LOGGER.info("ПРОВЕРКА | убрал воду прудов прошлых сцен: {} блоков", убрано);
        }
    }

    private static int брёвен(BoryaEntity б) {
        int всего = 0;
        for (int i = 0; i < б.bag().size(); ++i) {
            if (!б.bag().getStack(i).isIn(ItemTags.LOGS)) continue;
            всего += б.bag().getStack(i).getCount();
        }
        return всего;
    }

    private static void вРуку(Проверка.Сцена с, ItemStack ... что) {
        PlayerInventory инв = с.ты.getInventory();
        for (int i = 0; i < что.length; ++i) {
            инв.setStack((инв.selectedSlot + i) % 9, что[i]);
        }
    }

    private static void голоденТы(Проверка.Сцена с) {
        с.ты.getHungerManager().setFoodLevel(14);
    }

    private static void дождь(BoryaEntity б, boolean идёт) {
        ServerWorld мир = (ServerWorld)б.getEntityWorld();
        if (идёт) {
            мир.getServer().getOverworld().setWeather(0, 24000, true, false);
            мир.setRainGradient(1.0f);
        } else {
            мир.getServer().getOverworld().setWeather(24000, 0, false, false);
            мир.setRainGradient(0.0f);
        }
        Проверка.погодаТебе(мир.getServer(), идёт);
    }

    static PlayerEntity ты(BoryaEntity б) {
        return б.getEntityWorld().getClosestPlayer((Entity)б, 64.0);
    }
}

