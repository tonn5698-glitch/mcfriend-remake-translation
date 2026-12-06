package net.donila.friend.item;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.donila.friend.compat.Текст;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Яйцо Бори: использовать, чтобы призвать Борю (или не использовать). */
public final class BoryaEggItem extends Item {
    public BoryaEggItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack egg = user.getStackInHand(hand);
        if (world.isClient) {
            return TypedActionResult.success(egg);
        }
        if (!(user instanceof ServerPlayerEntity) || !(world instanceof ServerWorld)) {
            return TypedActionResult.fail(egg);
        }
        ServerPlayerEntity игрок = (ServerPlayerEntity)user;

        // Повторное использование яйца не создаёт второго Борю. Проверяем все
        // измерения и сохранение мира: Боря мог остаться в верхнем мире, пока
        // игрок в аду или Крае, и его чанк может быть не загружен.
        if (Появление.ужеЕсть(игрок)) {
            игрок.sendMessage((Text)Текст.literal(net.donila.friend.talk.Язык.т("Боря уже с тобой.")), false);
            return TypedActionResult.fail(egg);
        }

        BoryaEntity боря = Появление.появиться(игрок);
        if (боря == null) {
            return TypedActionResult.fail(egg);
        }
        Появление.закрепить(боря, игрок);
        боря.поздороваться(true);
        egg.decrement(1);
        world.playSound(null, user.getX(), user.getY(), user.getZ(),
            SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.NEUTRAL, 0.5f, 1.0f);
        игрок.sendMessage((Text)Текст.literal(net.donila.friend.talk.Язык.т("Боря: ну всё, я здесь!")), false);
        return TypedActionResult.success(egg);
    }
}
