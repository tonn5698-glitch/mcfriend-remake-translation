package net.donila.friend.task;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.mind.Settings;
import net.minecraft.entity.player.PlayerEntity;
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
        String language = Settings.get().language();
        if (language != null && language.startsWith("vi")) return "Đang quay về chỗ bạn";
        if (language != null && language.startsWith("en")) return "Returning to you";
        return "Возвращается к игроку";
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
            this.arrived = true;
            this.player.sendMessage(RecallText.arrivedEmpty(), false);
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
