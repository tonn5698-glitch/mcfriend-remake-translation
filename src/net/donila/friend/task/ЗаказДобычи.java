package net.donila.friend.task;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;

/** Заказ «добыть N блоков», который игрок даёт Боре через окно. */
public final class ЗаказДобычи {
    private boolean активен;
    private String блок = "";
    private int надо;
    private int добыто;
    private UUID хозяин;

    public boolean активен() {
        return this.активен;
    }

    public void начать(UUID хозяин, String блок, int надо) {
        this.активен = true;
        this.хозяин = хозяин;
        this.блок = блок;
        this.надо = Math.max(1, Math.min(128, надо));
        this.добыто = 0;
    }

    public void сбросить() {
        this.активен = false;
        this.блок = "";
        this.надо = 0;
        this.добыто = 0;
        this.хозяин = null;
    }

    public String блок() {
        return this.блок;
    }

    public int надо() {
        return this.надо;
    }

    public int добыто() {
        return this.добыто;
    }

    public UUID хозяин() {
        return this.хозяин;
    }

    /** Дерево не бросаем на середине: заказ растёт на остаток ствола. */
    public void дорубить(int ещё) {
        if (ещё > 0) {
            this.надо += ещё;
        }
    }

    public void добыл(int n) {
        this.добыто += n;
        if (this.добыто >= this.надо) {
            this.активен = false;
        }
    }

    public void save(NbtCompound nbt) {
        NbtCompound т = new NbtCompound();
        т.putBoolean("активен", this.активен);
        т.putString("блок", this.блок);
        т.putInt("надо", this.надо);
        т.putInt("добыто", this.добыто);
        if (this.хозяин != null) {
            т.putUuid("хозяин", this.хозяин);
        }
        nbt.put("ЗаказДобычи", (net.minecraft.nbt.NbtElement)т);
    }

    public void load(NbtCompound nbt) {
        this.сбросить();
        if (!nbt.contains("ЗаказДобычи")) {
            return;
        }
        NbtCompound т = nbt.getCompound("ЗаказДобычи");
        this.активен = т.getBoolean("активен");
        this.блок = т.getString("блок");
        this.надо = т.getInt("надо");
        this.добыто = т.getInt("добыто");
        if (т.containsUuid("хозяин")) {
            this.хозяин = т.getUuid("хозяин");
        }
    }
}
