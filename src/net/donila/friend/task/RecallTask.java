package net.donila.friend.task;

import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.mind.Settings;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

public final class RecallTask implements Task {
    private final PlayerEntity player;
    private BlockPos lastTarget;
    private double lastDistance;
    private int stalledTicks;
    private int repathAt;
    private boolean arrived;
    private boolean invalid;

    public RecallTask(PlayerEntity player) {
        this.player = player;
    }

    @Override
    public String name() {
        return "vi".equals(Settings.get().language())
            ? "\u0110ang quay v\u1ec1 ch\u1ed7 b\u1ea1n"
            : "\u0412\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442\u0441\u044f \u043a \u0438\u0433\u0440\u043e\u043a\u0443";
    }

    @Override
    public int rank() {
        return Integer.MAX_VALUE;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        who.stop();
        who.flip("ходить за мной", true);
        who.hurry(true);
        who.догоняет(true);
        who.вплавь(true);
        who.строить(false);
        who.присесть(false);
        this.lastDistance = who.distanceTo(this.player);
        this.stalledTicks = 0;
        this.lastTarget = null;
        this.repathAt = who.age;
        this.sendToPlayer(who);
    }

    private void sendToPlayer(BoryaEntity who) {
        BlockPos target = this.player.getBlockPos();
        boolean sent = who.WalkTo(target);
        this.lastTarget = sent ? target.toImmutable() : null;
        this.repathAt = who.age + 20;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (this.player == null || !this.player.isAlive() || this.player.getWorld() != who.getWorld()) {
            this.invalid = true;
            who.stop();
            if (this.player != null && this.player.isAlive()) {
                this.player.sendMessage(RecallText.otherDimension(), false);
            }
            return;
        }

        double distance = who.distanceTo(this.player);
        if (distance <= 2.5) {
            who.stop();
            int dropped = this.dropLoot(who);
            this.arrived = true;
            if (dropped > 0) {
                this.player.sendMessage(RecallText.arrived(dropped), false);
            } else {
                this.player.sendMessage(RecallText.arrivedEmpty(), false);
            }
            return;
        }

        if (distance < this.lastDistance - 0.25) {
            this.lastDistance = distance;
            this.stalledTicks = 0;
        } else {
            ++this.stalledTicks;
        }

        BlockPos target = this.player.getBlockPos();
        boolean moved = this.lastTarget == null || this.lastTarget.getSquaredDistance(target) > 4.0;
        boolean noPath = who.цельХода() == null && who.age >= this.repathAt;
        boolean stuck = this.stalledTicks >= 100 && who.age >= this.repathAt;
        if (moved || noPath || stuck) {
            if (stuck) {
                who.stop();
                this.lastTarget = null;
            }
            this.sendToPlayer(who);
            this.stalledTicks = 0;
        }

        who.hurry(distance > 8.0);
        who.догоняет(true);
        who.вплавь(true);
    }

    private int dropLoot(BoryaEntity who) {
        Inventory bag = who.bag();
        int dropped = 0;
        for (int slot = 0; slot < 27; ++slot) {
            dropped += this.dropSlot(who, bag, slot);
        }
        for (int slot : МешокБори.БЛОКИ) {
            dropped += this.dropSlot(who, bag, slot);
        }
        return dropped;
    }

    private int dropSlot(BoryaEntity who, Inventory bag, int slot) {
        ItemStack stack = bag.getStack(slot);
        if (stack.isEmpty()) {
            return 0;
        }
        if (Toss.подНоги(who, stack.copy(), this.player.getPos()) == null) {
            return 0;
        }
        bag.setStack(slot, ItemStack.EMPTY);
        return 1;
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        who.hurry(false);
        who.догоняет(false);
        who.вплавь(false);
        who.строить(false);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return this.arrived || this.invalid || this.player == null
            || !this.player.isAlive() || this.player.getWorld() != who.getWorld();
    }
}
