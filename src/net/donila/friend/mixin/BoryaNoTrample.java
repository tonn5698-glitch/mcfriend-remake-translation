package net.donila.friend.mixin;

import net.donila.friend.entity.BoryaEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Боря не вытаптывает грядки. Он прыгает по многим поводам (ступеньки на
 * пути, бой, рубка в прыжке), и каждый прыжок на пашню мог превратить её в
 * землю вместе с посевами. Запрещать каждый прыжок отдельно ненадёжно,
 * поэтому пропускаем само вытаптывание — только для Бори; урон от падения
 * и поведение для игроков и мобов не меняются.
 */
@Mixin(value = {FarmlandBlock.class})
public abstract class BoryaNoTrample {
    @Redirect(method = {"onLandedUpon"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/block/FarmlandBlock;setToDirt(Lnet/minecraft/entity/Entity;Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)V"))
    private void mcfriend$неТопчет(Entity кто, BlockState состояние, World мир, BlockPos где) {
        if (кто instanceof BoryaEntity) {
            return;
        }
        FarmlandBlock.setToDirt(кто, состояние, мир, где);
    }
}
