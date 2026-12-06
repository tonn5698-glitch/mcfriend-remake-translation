package net.donila.friend.compat;

import net.minecraft.text.KeybindText;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.text.TranslatableText;

/**
 * В 1.16.5 у Text нет статических literal()/translatable()/empty().
 * Шим держит те же имена, чтобы не править 141 вызов вручную.
 */
public final class Текст {
    private Текст() {
    }

    public static MutableText literal(String text) {
        return new LiteralText(text);
    }

    public static MutableText translatable(String key, Object... args) {
        return new TranslatableText(key, args);
    }

    public static MutableText keybind(String key) {
        return new KeybindText(key);
    }

    public static MutableText empty() {
        return new LiteralText("");
    }
}
