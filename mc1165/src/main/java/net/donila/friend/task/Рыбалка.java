package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BoryaSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Навык «Рыбалка»: Боря ловит рыбу рядом с водой и несёт её игроку. */
public final class Рыбалка implements Task {
    static final int RANK = 2;
    private BlockPos вода;
    private int конец;
    private int поймал;
    private boolean сказал;

    @Override
    public String name() {
        return "ловит рыбу";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!BoryaSkills.есть(BoryaSkills.РЫБАЛКА) || who.isSleeping() || who.вОбмороке() || who.ordered()) {
            return false;
        }
        // Без удочки рыбу не ловим: раньше Боря «доставал» её из воздуха,
        // даже когда игрок просто разлил ведро воды.
        if (!Рыбалка.естьУдочка(who)) {
            return false;
        }
        World world = who.getEntityWorld();
        if (!(world instanceof ServerWorld)) {
            return false;
        }
        PlayerEntity ты = Рыбалка.свой(who, 12.0);
        BlockPos центр = ты != null ? ты.getBlockPos() : who.getBlockPos();
        if (ты == null && !who.уДома() && !who.рыбачитьПросили()) {
            return false;
        }
        return this.найтиВоду((ServerWorld)world, центр) != null;
    }

    /** Ближайший игрок, но только свой: чужому рыбу не отдаём. */
    private static PlayerEntity свой(BoryaEntity who, double радиус) {
        PlayerEntity ты = who.getEntityWorld().getClosestPlayer((Entity)who, радиус);
        return ты != null && !ты.isSpectator() && ты.isAlive() && who.мой(ты) ? ты : null;
    }

    private BlockPos найтиВоду(ServerWorld мир, BlockPos центр) {
        BlockPos.Mutable к = new BlockPos.Mutable();
        // Ищем воду не только на уровне ног: пруд может быть на берегу выше
        // или ниже, а раньше такой Боря не видел и «ловил» без воды.
        for (int dy = -3; dy <= 2; ++dy) {
            for (int dx = -8; dx <= 8; ++dx) {
                for (int dz = -8; dz <= 8; ++dz) {
                    к.set(центр.getX() + dx, центр.getY() + dy, центр.getZ() + dz);
                    if (мир.getFluidState((BlockPos)к).isIn(FluidTags.WATER)) {
                        return к.toImmutable();
                    }
                }
            }
        }
        return null;
    }

    private static boolean естьУдочка(BoryaEntity who) {
        for (int i = 0; i < who.bag().size(); ++i) {
            ItemStack стек = who.bag().getStack(i);
            if (!стек.isEmpty() && стек.isOf(Items.FISHING_ROD)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void begin(BoryaEntity who) {
        ServerWorld мир = (ServerWorld)who.getEntityWorld();
        PlayerEntity ты = Рыбалка.свой(who, 12.0);
        this.вода = this.найтиВоду(мир, ты != null ? ты.getBlockPos() : who.getBlockPos());
        this.конец = who.age + 1000;
        this.поймал = 0;
        this.сказал = false;
        if (this.вода != null) {
            who.WalkTo(this.вода);
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.сказал) {
            this.сказал = Remark.сказать(who, Lines.РЫБАЛКА, this);
        }
        if (this.вода == null || who.age % 120 != 0) {
            return;
        }
        PlayerEntity ты = Рыбалка.свой(who, 12.0);
        if (ты != null) {
            // Готовую рыбу отдаём сразу; сырую сперва жарит задача «Готовит».
            ItemStack готовое = Рыбалка.взятьГотовое(who);
            if (!готовое.isEmpty()) {
                Toss.подНоги(who, готовое, ты.getEyePos());
                return;
            }
        }
        if (who.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(this.вода)) > 16.0) {
            who.WalkTo(this.вода);
            return;
        }
        int сколько = net.donila.friend.skills.BoryaSkills.есть(net.donila.friend.skills.BoryaSkills.УЛОВ) ? 2 : 1;
        ItemStack рыба = new ItemStack((net.minecraft.item.ItemConvertible)(who.getRandom().nextBoolean() ? Items.COD : Items.SALMON), сколько);
        ItemStack остаток = who.stow(рыба);
        if (!остаток.isEmpty()) {
            McFriend.LOGGER.info("Боря: поймал рыбу, но мешок полон — улов пропал");
        }
        ++this.поймал;
        McFriend.LOGGER.info("Боря: поймал рыбу — {}", рыба.getItem().getName().getString());
    }

    private static ItemStack взятьГотовое(BoryaEntity who) {
        ItemStack взял = Toss.take(who.bag(), new ItemStack((net.minecraft.item.ItemConvertible)Items.COOKED_COD), 1);
        if (!взял.isEmpty()) {
            return взял;
        }
        return Toss.take(who.bag(), new ItemStack((net.minecraft.item.ItemConvertible)Items.COOKED_SALMON), 1);
    }

    @Override
    public boolean done(BoryaEntity who) {
        return who.age >= this.конец || this.поймал >= 4 || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
    }
}
