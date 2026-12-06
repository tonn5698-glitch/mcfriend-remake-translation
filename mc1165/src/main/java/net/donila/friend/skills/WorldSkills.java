/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.skills.BoryaProgress;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

public final class WorldSkills
extends PersistentState {
    private static final String ИМЯ = "mcfriend_skills";
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    private static final List<String> ИНСТРУМЕНТЫ_НА_СТЕНДЕ = List.of("borya.и1", "borya.и2", "borya.и3", "borya.и4", "borya.и5");
    private static final PersistentState.Type<WorldSkills> FACTORY = new PersistentState.Type<>(WorldSkills::новая, WorldSkills::load, null);
    private static volatile WorldSkills сейчас = new WorldSkills();
    volatile List<String> открытые = List.of();
    volatile int очкиБоя;
    volatile int уровеньБоя;
    volatile int опытБоя;
    volatile List<Integer> стенкиПоказаны;
    volatile List<String> узлыПоказаны;
    volatile Integer ступеньБояПоказана;
    volatile boolean замокБояСломан;
    volatile long прожито = -1L;
    volatile long часыБыли = -1L;
    volatile int очкиБориВзято;
    volatile int очкиБориПоказано;
    volatile Integer ступеньБориПоказана;
    volatile int очкиШахты;
    volatile int уровеньШахты;
    volatile int опытШахты;
    volatile List<Integer> стенкиШахтыПоказаны;
    volatile List<String> узлыШахтыПоказаны;
    volatile Integer ступеньШахтыПоказана;
    volatile boolean киркаШахтыПоказана;
    volatile long вместеВШахте;
    volatile List<String> рудыУчёбы = List.of();
    volatile boolean первыйУголь;
    volatile boolean первоеЖелезо;
    volatile boolean первыйЛазурит;
    volatile List<String> первыеРуды = List.of();
    volatile boolean первоеКопаниеЖдёт;
    volatile long окноШахтыОткрылосьМс;
    volatile boolean вернулсяВИгру;
    volatile long первоеКопаниеЖдётСМс;
    // Прокачки сада/стада/дружбы раньше жили в обычном ConcurrentHashMap
    // и терялись при перезапуске. Теперь хранятся в сохранении мира.
    // Ступени от 0: на свежем мире ветка ещё не прокачана, и экран навыков
    // не должен показывать фантомный «1» и заполненную шкалу (issue #5).
    volatile int ступеньСада;
    volatile int ступеньСтада;
    volatile int ступеньСтройки;
    volatile int очкиСтройки;
    volatile int ступеньДружбы;
    // Свои очки каждой ветки: очки Бори сюда больше не попадают.
    volatile int очкиСада;
    volatile int очкиСтада;
    volatile int очкиДружбы;

    private WorldSkills() {
    }

    private static WorldSkills новая() {
        WorldSkills п = new WorldSkills();
        if (СТЕНД) {
            п.открытые = ИНСТРУМЕНТЫ_НА_СТЕНДЕ;
        }
        п.стартовые();
        return п;
    }

    /**
     * Первая ступень «Строительства» — не покупка, а стартовое умение:
     * иначе ветка показывала «Можно взять — нужно очко», хотя первое очко
     * даётся только за готовую постройку. Остальные ступени покупаются.
     */
    private void стартовые() {
        if (this.открытые.contains("build.oak_log")) {
            return;
        }
        ArrayList<String> новые = new ArrayList<String>(this.открытые);
        новые.add("build.oak_log");
        this.открытые = List.copyOf(новые);
        this.изменено();
    }

    public static WorldSkills get() {
        return сейчас;
    }

    public static void register() {
        ServerWorldEvents.LOAD.register((сервер, мир) -> {
            if (мир.getRegistryKey() == World.OVERWORLD) {
                WorldSkills.открыт(мир);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(сервер -> {
            сейчас = new WorldSkills();
        });
        ServerTickEvents.END_SERVER_TICK.register(сервер -> BoryaProgress.тик(сервер.getOverworld()));
    }

    private static void открыт(ServerWorld мир) {
        сейчас = (WorldSkills)мир.getPersistentStateManager().getOrCreate(FACTORY, ИМЯ);
        сейчас.стартовые();
    }

    void изменено() {
        this.markDirty();
    }

    private static WorldSkills load(NbtCompound тег, RegistryWrapper.WrapperLookup реестры) {
        WorldSkills п = new WorldSkills();
        п.открытые = WorldSkills.строки(тег, "открытые");
        п.очкиБоя = тег.getInt("очкиБоя");
        п.уровеньБоя = тег.getInt("уровеньБоя");
        п.опытБоя = тег.getInt("опытБоя");
        п.стенкиПоказаны = тег.contains("стенкиПоказаны") ? WorldSkills.числа(тег, "стенкиПоказаны") : null;
        п.узлыПоказаны = тег.contains("узлыПоказаны") ? WorldSkills.строки(тег, "узлыПоказаны") : null;
        п.ступеньБояПоказана = тег.contains("ступеньБояПоказана") ? Integer.valueOf(тег.getInt("ступеньБояПоказана")) : null;
        п.замокБояСломан = тег.getBoolean("замокБояСломан");
        п.прожито = тег.contains("прожито") ? тег.getLong("прожито") : -1L;
        п.часыБыли = тег.contains("часыБыли") ? тег.getLong("часыБыли") : -1L;
        п.очкиБориВзято = тег.getInt("очкиБориВзято");
        п.очкиБориПоказано = тег.getInt("очкиБориПоказано");
        п.ступеньБориПоказана = тег.contains("ступеньБориПоказана") ? Integer.valueOf(тег.getInt("ступеньБориПоказана")) : null;
        п.очкиШахты = тег.getInt("очкиШахты");
        п.уровеньШахты = тег.getInt("уровеньШахты");
        п.опытШахты = тег.getInt("опытШахты");
        п.стенкиШахтыПоказаны = тег.contains("стенкиШахтыПоказаны") ? WorldSkills.числа(тег, "стенкиШахтыПоказаны") : null;
        п.узлыШахтыПоказаны = тег.contains("узлыШахтыПоказаны") ? WorldSkills.строки(тег, "узлыШахтыПоказаны") : null;
        п.ступеньШахтыПоказана = тег.contains("ступеньШахтыПоказана") ? Integer.valueOf(тег.getInt("ступеньШахтыПоказана")) : null;
        п.киркаШахтыПоказана = тег.getBoolean("киркаШахтыПоказана");
        п.вместеВШахте = тег.getLong("вместеВШахте");
        п.рудыУчёбы = тег.contains("рудыУчёбы") ? WorldSkills.строки(тег, "рудыУчёбы") : List.of();
        п.первыйУголь = тег.getBoolean("первыйУголь");
        п.первоеЖелезо = тег.getBoolean("первоеЖелезо");
        п.первыйЛазурит = тег.getBoolean("первыйЛазурит");
        п.первыеРуды = тег.contains("первыеРуды") ? WorldSkills.строки(тег, "первыеРуды") : List.of();
        п.первоеКопаниеЖдёт = тег.getBoolean("первоеКопаниеЖдёт");
        п.ступеньСада = Math.max(0, тег.getInt("ступеньСада"));
        п.ступеньСтада = Math.max(0, тег.getInt("ступеньСтада"));
        п.ступеньДружбы = Math.max(0, тег.getInt("ступеньДружбы"));
        п.ступеньСтройки = Math.max(0, тег.getInt("ступеньСтройки"));
        п.очкиСтройки = Math.max(0, тег.getInt("очкиСтройки"));
        п.очкиСада = Math.max(0, тег.getInt("очкиСада"));
        п.очкиСтада = Math.max(0, тег.getInt("очкиСтада"));
        п.очкиДружбы = Math.max(0, тег.getInt("очкиДружбы"));
        return п;
    }

    public NbtCompound writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        NbtList открытые = new NbtList();
        this.открытые.forEach(s -> открытые.add(NbtString.of((String)s)));
        nbt.put("открытые", (NbtElement)открытые);
        nbt.putInt("очкиБоя", this.очкиБоя);
        nbt.putInt("уровеньБоя", this.уровеньБоя);
        nbt.putInt("опытБоя", this.опытБоя);
        if (this.стенкиПоказаны != null) {
            final NbtList стенки = new NbtList();
            this.стенкиПоказаны.forEach(i -> стенки.add(NbtInt.of((int)i)));
            nbt.put("стенкиПоказаны", (NbtElement)стенки);
        }
        if (this.узлыПоказаны != null) {
            final NbtList узлы = new NbtList();
            this.узлыПоказаны.forEach(s -> узлы.add(NbtString.of((String)s)));
            nbt.put("узлыПоказаны", (NbtElement)узлы);
        }
        if (this.ступеньБояПоказана != null) {
            nbt.putInt("ступеньБояПоказана", this.ступеньБояПоказана.intValue());
        }
        nbt.putBoolean("замокБояСломан", this.замокБояСломан);
        nbt.putLong("прожито", this.прожито);
        nbt.putLong("часыБыли", this.часыБыли);
        nbt.putInt("очкиБориВзято", this.очкиБориВзято);
        nbt.putInt("очкиБориПоказано", this.очкиБориПоказано);
        if (this.ступеньБориПоказана != null) {
            nbt.putInt("ступеньБориПоказана", this.ступеньБориПоказана.intValue());
        }
        nbt.putInt("очкиШахты", this.очкиШахты);
        nbt.putInt("уровеньШахты", this.уровеньШахты);
        nbt.putInt("опытШахты", this.опытШахты);
        if (this.стенкиШахтыПоказаны != null) {
            final NbtList стенкиШахты = new NbtList();
            this.стенкиШахтыПоказаны.forEach(i -> стенкиШахты.add(NbtInt.of((int)i)));
            nbt.put("стенкиШахтыПоказаны", (NbtElement)стенкиШахты);
        }
        if (this.узлыШахтыПоказаны != null) {
            final NbtList узлыШахты = new NbtList();
            this.узлыШахтыПоказаны.forEach(s -> узлыШахты.add(NbtString.of((String)s)));
            nbt.put("узлыШахтыПоказаны", (NbtElement)узлыШахты);
        }
        if (this.ступеньШахтыПоказана != null) {
            nbt.putInt("ступеньШахтыПоказана", this.ступеньШахтыПоказана.intValue());
        }
        nbt.putBoolean("киркаШахтыПоказана", this.киркаШахтыПоказана);
        nbt.putLong("вместеВШахте", this.вместеВШахте);
        NbtList руды = new NbtList();
        this.рудыУчёбы.forEach(s -> руды.add(NbtString.of((String)s)));
        nbt.put("рудыУчёбы", (NbtElement)руды);
        nbt.putBoolean("первыйУголь", this.первыйУголь);
        nbt.putBoolean("первоеЖелезо", this.первоеЖелезо);
        nbt.putBoolean("первыйЛазурит", this.первыйЛазурит);
        NbtList первые = new NbtList();
        this.первыеРуды.forEach(s -> первые.add(NbtString.of((String)s)));
        nbt.put("первыеРуды", (NbtElement)первые);
        nbt.putBoolean("первоеКопаниеЖдёт", this.первоеКопаниеЖдёт);
        nbt.putInt("ступеньСада", this.ступеньСада);
        nbt.putInt("ступеньСтада", this.ступеньСтада);
        nbt.putInt("ступеньДружбы", this.ступеньДружбы);
        nbt.putInt("ступеньСтройки", this.ступеньСтройки);
        nbt.putInt("очкиСтройки", this.очкиСтройки);
        nbt.putInt("очкиСада", this.очкиСада);
        nbt.putInt("очкиСтада", this.очкиСтада);
        nbt.putInt("очкиДружбы", this.очкиДружбы);
        return nbt;
    }

    private static List<String> строки(NbtCompound тег, String ключ) {
        ArrayList<String> с = new ArrayList<String>();
        NbtList список = тег.getList(ключ, 8);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getString(i));
        }
        return List.copyOf(с);
    }

    private static List<Integer> числа(NbtCompound тег, String ключ) {
        ArrayList<Integer> с = new ArrayList<Integer>();
        NbtList список = тег.getList(ключ, 3);
        for (int i = 0; i < список.size(); ++i) {
            с.add(список.getInt(i));
        }
        return List.copyOf(с);
    }
}

