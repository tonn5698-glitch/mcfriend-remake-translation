/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.МирВокругБори;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Equipment;
import net.minecraft.item.ItemStack;
import net.donila.friend.compat.Registries;
import net.minecraft.util.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

public final class ОкноБори
extends ScreenHandler {
    public static final ScreenHandlerType<ОкноБори> ТИП = (ScreenHandlerType)Registry.register((Registry)Registries.SCREEN_HANDLER, (Identifier)McFriend.id("borya_window"), new ScreenHandlerType(ОкноБори::new, FeatureFlags.VANILLA_FEATURES));
    public static final int БОРИНЫХ = 12;
    public static final int ПЕРВАЯ_БРОНЯ = 8;
    public static final EquipmentSlot[] БРОНЯ = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final BoryaEntity чей;
    public final МирВокругБори.Послано мир = new МирВокругБори.Послано();

    public ОкноБори(int id, PlayerInventory твой) {
        this(id, (Inventory)new МешокБори(), new Броня(null), null);
    }

    public ОкноБори(int id, PlayerInventory твой, BoryaEntity боря) {
        this(id, боря.bag(), new Броня(боря), боря);
    }

    private ОкноБори(int id, Inventory мешок, Inventory броня, BoryaEntity боря) {
        super(ТИП, id);
        int i;
        this.чей = боря;
        for (i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            this.addSlot(new Смотреть(мешок, МешокБори.В_ОКНЕ[i]));
        }
        for (i = 0; i < БРОНЯ.length; ++i) {
            this.addSlot(new Смотреть(броня, i));
        }
    }

    public BoryaEntity чей() {
        return this.чей;
    }

    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
    }

    public boolean canUse(PlayerEntity player) {
        return this.чей == null || this.чей.isAlive() && !this.чей.isRemoved();
    }

    public static final class Броня
    implements Inventory {
        private final BoryaEntity боря;
        private final DefaultedList<ItemStack> у_клиента = DefaultedList.ofSize((int)4, ItemStack.EMPTY);

        public Броня(BoryaEntity боря) {
            this.боря = боря;
        }

        public int size() {
            return 4;
        }

        public boolean isEmpty() {
            for (int i = 0; i < 4; ++i) {
                if (this.getStack(i).isEmpty()) continue;
                return false;
            }
            return true;
        }

        public ItemStack getStack(int slot) {
            return this.боря == null ? (ItemStack)this.у_клиента.get(slot) : this.боря.getEquippedStack(БРОНЯ[slot]);
        }

        public ItemStack removeStack(int slot, int amount) {
            ItemStack там = this.getStack(slot);
            if (там.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack взял = там.split(amount);
            if (там.isEmpty()) {
                this.setStack(slot, ItemStack.EMPTY);
            }
            return взял;
        }

        public ItemStack removeStack(int slot) {
            ItemStack там = this.getStack(slot);
            this.setStack(slot, ItemStack.EMPTY);
            return там;
        }

        public void setStack(int slot, ItemStack stack) {
            if (this.боря == null) {
                this.у_клиента.set(slot, stack);
            } else {
                this.боря.equipStack(БРОНЯ[slot], stack);
            }
        }

        public boolean isValid(int slot, ItemStack stack) {
            Equipment в = Equipment.fromStack((ItemStack)stack);
            return в != null && в.getSlotType() == БРОНЯ[slot];
        }

        public int getMaxCountPerStack() {
            return 1;
        }

        public void markDirty() {
        }

        public boolean canPlayerUse(PlayerEntity player) {
            return true;
        }

        public void clear() {
            for (int i = 0; i < 4; ++i) {
                this.setStack(i, ItemStack.EMPTY);
            }
        }
    }

    private static final class Смотреть
    extends Slot {
        Смотреть(Inventory ящик, int место) {
            super(ящик, место, 0, 0);
        }

        public boolean canInsert(ItemStack stack) {
            return false;
        }

        public boolean canTakeItems(PlayerEntity playerEntity) {
            return false;
        }
    }
}

