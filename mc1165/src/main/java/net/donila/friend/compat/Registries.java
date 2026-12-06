package net.donila.friend.compat;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.registry.Registry;

/**
 * В 1.16.5 реестры лежат в net.minecraft.util.registry.Registry,
 * а класса Registries ещё нет. Шим сохраняет имена 1.21.
 */
public final class Registries {
    private Registries() {
    }

    public static final Registry<Item> ITEM = Registry.ITEM;
    public static final Registry<Block> BLOCK = Registry.BLOCK;
    public static final Registry<EntityType<?>> ENTITY_TYPE = Registry.ENTITY_TYPE;
    public static final Registry<ScreenHandlerType<?>> SCREEN_HANDLER = Registry.SCREEN_HANDLER;
    public static final Registry<SoundEvent> SOUND_EVENT = Registry.SOUND_EVENT;
}
