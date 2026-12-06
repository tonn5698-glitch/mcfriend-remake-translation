package net.donila.friend.task;

import net.donila.friend.mind.Settings;
import net.minecraft.text.Text;

public final class RecallText {
    private RecallText() {}

    private static boolean vietnamese() {
        return "vi".equals(Settings.get().language());
    }

    public static Text started() {
        return Text.literal(vietnamese()
            ? "Borya \u0111\u00e3 d\u1eebng m\u1ecdi vi\u1ec7c v\u00e0 \u0111ang quay v\u1ec1 ch\u1ed7 b\u1ea1n."
            : "\u0411\u043e\u0440\u044f \u043e\u0442\u043c\u0435\u043d\u044f\u0435\u0442 \u0432\u0441\u0435 \u0434\u0435\u043b\u0430 \u0438 \u0432\u043e\u0437\u0432\u0440\u0430\u0449\u0430\u0435\u0442\u0441\u044f \u043a \u0442\u0435\u0431\u0435.");
    }

    public static Text none() {
        return Text.literal(vietnamese()
            ? "Kh\u00f4ng t\u00ecm th\u1ea5y Borya c\u1ee7a b\u1ea1n trong th\u1ebf gi\u1edbi n\u00e0y."
            : "\u0412 \u044d\u0442\u043e\u043c \u043c\u0438\u0440\u0435 \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d \u0442\u0432\u043e\u0439 \u0411\u043e\u0440\u044f.");
    }

    public static Text cant() {
        return Text.literal(vietnamese()
            ? "Borya hi\u1ec7n kh\u00f4ng th\u1ec3 di chuy\u1ec3n."
            : "\u0411\u043e\u0440\u044f \u0441\u0435\u0439\u0447\u0430\u0441 \u043d\u0435 \u043c\u043e\u0436\u0435\u0442 \u0434\u0432\u0438\u0433\u0430\u0442\u044c\u0441\u044f.");
    }

    public static Text otherDimension() {
        return Text.literal(vietnamese()
            ? "Borya kh\u00f4ng th\u1ec3 theo b\u1ea1n sang th\u1ebf gi\u1edbi kh\u00e1c."
            : "\u0411\u043e\u0440\u044f \u043d\u0435 \u043c\u043e\u0436\u0435\u0442 \u043f\u0435\u0440\u0435\u0439\u0442\u0438 \u0437\u0430 \u0442\u043e\u0431\u043e\u0439 \u0432 \u0434\u0440\u0443\u0433\u043e\u0435 \u0438\u0437\u043c\u0435\u0440\u0435\u043d\u0438\u0435.");
    }

    public static Text arrived(int stacks) {
        return Text.literal(vietnamese()
            ? "Borya \u0111\u00e3 tr\u1edf v\u1ec1 v\u00e0 th\u1ea3 xu\u1ed1ng " + stacks + " ch\u1ed3ng v\u1eadt ph\u1ea9m."
            : "\u0411\u043e\u0440\u044f \u0432\u0435\u0440\u043d\u0443\u043b\u0441\u044f \u0438 \u0432\u044b\u0431\u0440\u043e\u0441\u0438\u043b \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b: " + stacks + ".");
    }

    public static Text arrivedEmpty() {
        return Text.literal(vietnamese()
            ? "Borya \u0111\u00e3 tr\u1edf v\u1ec1."
            : "\u0411\u043e\u0440\u044f \u0432\u0435\u0440\u043d\u0443\u043b\u0441\u044f.");
    }
}
