package net.donila.friend.build;

import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

/** Один заказ на постройку: что, где, откуда брать ресурсы и на каком шаге. */
public final class Проект {
    private final Чертёж.Вид вид;
    private final BlockPos место;
    private final BlockPos сундук;
    private final UUID хозяин;
    private int шаг;
    private boolean готов;

    public Проект(Чертёж.Вид вид, BlockPos место, BlockPos сундук, UUID хозяин) {
        this.вид = вид;
        this.место = место.toImmutable();
        this.сундук = сундук == null ? null : сундук.toImmutable();
        this.хозяин = хозяин;
    }

    public Чертёж.Вид вид() {
        return this.вид;
    }

    public BlockPos место() {
        return this.место;
    }

    public BlockPos сундук() {
        return this.сундук;
    }

    public UUID хозяин() {
        return this.хозяин;
    }

    public int шаг() {
        return this.шаг;
    }

    public void шаг(int n) {
        this.шаг = n;
    }

    public boolean готов() {
        return this.готов;
    }

    public void готов(boolean да) {
        this.готов = да;
    }

    public NbtCompound writeNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putString("вид", this.вид.name());
        nbt.putInt("x", this.место.getX());
        nbt.putInt("y", this.место.getY());
        nbt.putInt("z", this.место.getZ());
        if (this.сундук != null) {
            nbt.putInt("sx", this.сундук.getX());
            nbt.putInt("sy", this.сундук.getY());
            nbt.putInt("sz", this.сундук.getZ());
        }
        if (this.хозяин != null) {
            nbt.putString("хозяин", this.хозяин.toString());
        }
        nbt.putInt("шаг", this.шаг);
        nbt.putBoolean("готов", this.готов);
        return nbt;
    }

    public static Проект readNbt(NbtCompound nbt) {
        Чертёж.Вид вид;
        try {
            вид = Чертёж.Вид.valueOf(nbt.getString("вид"));
        }
        catch (RuntimeException fault) {
            return null;
        }
        BlockPos место = new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"));
        BlockPos сундук = nbt.contains("sx") ? new BlockPos(nbt.getInt("sx"), nbt.getInt("sy"), nbt.getInt("sz")) : null;
        UUID хозяин = null;
        if (nbt.contains("хозяин")) {
            try {
                хозяин = UUID.fromString(nbt.getString("хозяин"));
            }
            catch (IllegalArgumentException fault) {
                хозяин = null;
            }
        }
        Проект проект = new Проект(вид, место, сундук, хозяин);
        проект.шаг(nbt.getInt("шаг"));
        проект.готов(nbt.getBoolean("готов"));
        return проект;
    }
}
