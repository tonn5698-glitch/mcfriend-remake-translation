package net.donila.friend.task;

import net.donila.friend.mind.Settings;
import net.minecraft.text.Text;

public final class RecallText {
    private RecallText() {}

    private static String language() {
        String language = Settings.get().language();
        return language == null ? "ru" : language.toLowerCase(java.util.Locale.ROOT);
    }

    private static boolean vietnamese() { return language().startsWith("vi"); }
    private static boolean english() { return language().startsWith("en"); }

    public static Text started() {
        return Text.literal(vietnamese()
            ? "Borya đã dừng mọi việc và đang quay về chỗ bạn."
            : english() ? "Borya is cancelling his tasks and returning to you."
            : "Боря отменяет все дела и возвращается к тебе.");
    }

    public static Text none() {
        return Text.literal(vietnamese()
            ? "Không tìm thấy Borya của bạn trong thế giới này."
            : english() ? "Your Borya could not be found in this world."
            : "В этом мире не найден твой Боря.");
    }

    public static Text cant() {
        return Text.literal(vietnamese()
            ? "Borya hiện không thể di chuyển."
            : english() ? "Borya cannot move right now."
            : "Боря сейчас не может двигаться.");
    }

    public static Text otherDimension() {
        return Text.literal(vietnamese()
            ? "Borya không thể theo bạn sang thế giới khác."
            : english() ? "Borya cannot follow you to another dimension."
            : "Боря не может перейти за тобой в другое измерение.");
    }

    public static Text arrivedEmpty() {
        return Text.literal(vietnamese()
            ? "Borya đã trở về."
            : english() ? "Borya has returned."
            : "Боря вернулся.");
    }
}
