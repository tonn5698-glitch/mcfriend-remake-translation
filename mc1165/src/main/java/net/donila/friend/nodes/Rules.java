/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;

import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.SwordItem;

final class Rules {
    static final String ЛИШНЕЕ = "лишнее";
    static final String ЕДА = "еда";
    static final String СЪЕДОБНАЯ_ЕДА = "съедобная еда";
    static final String ОТРАВА = "отрава";
    static final String ИНСТРУМЕНТ = "инструмент";
    static final String ЧТО_НИБУДЬ = "что-нибудь";

    private Rules() {
    }

    static Predicate<ItemStack> of(String name) {
        return switch (name) {
            case ЛИШНЕЕ -> stack -> !Rules.mine(stack);
            case ЕДА -> stack -> stack.contains(DataComponentTypes.FOOD);
            case СЪЕДОБНАЯ_ЕДА -> stack -> stack.contains(DataComponentTypes.FOOD) && !Rules.poisons(stack);
            case ОТРАВА -> Rules::poisons;
            case ИНСТРУМЕНТ -> Rules::tool;
            case ЧТО_НИБУДЬ -> stack -> !stack.isEmpty();
            default -> throw new IllegalArgumentException("правила «" + name + "» мод не знает");
        };
    }

    private static boolean poisons(ItemStack stack) {
        FoodComponent food = (FoodComponent)stack.get(DataComponentTypes.FOOD);
        if (food == null) {
            return false;
        }
        for (FoodComponent.StatusEffectEntry chance : food.effects()) {
            if (((StatusEffect)chance.effect().getEffectType().value()).isBeneficial()) continue;
            return true;
        }
        return false;
    }

    private static boolean tool(ItemStack stack) {
        return stack.getItem() instanceof MiningToolItem || stack.getItem() instanceof SwordItem || stack.getItem() instanceof ShearsItem;
    }

    private static boolean mine(ItemStack stack) {
        return Rules.tool(stack) || stack.contains(DataComponentTypes.FOOD);
    }
}

