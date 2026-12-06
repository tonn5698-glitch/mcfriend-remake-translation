package net.donila.friend.wheel;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.mind.Settings;

/** Тексты ответов колеса на языке из config (language). Ключ — русский оригинал. */
public final class WheelText {
    private static final Map<String, String> VI = new HashMap<>();

    static {
        String[] пары = {
        "Иди за мной", "Đi theo tôi",
        "Можешь не ходить за мной", "Không cần đi theo tôi nữa",
        "Иди домой", "Về nhà đi",
        "Иди к этому блоку", "Đi đến khối này",
        "Лутай данж и неси лут", "Dọn hầm ngục và mang chiến lợi phẩm về",
        "Отдай мне руду", "Đưa quặng cho tôi",
        "Разбудить Борю", "Đánh thức Borya",
        "Это твоя кровать", "Đó là giường của bạn",
        "Это тебе", "Cái này cho bạn",
        "Пошли", "Đi thôi",
        "Нет", "Không",
        "Добудь дерева", "Lấy gỗ đi",
        "Руби руками", "Chặt bằng tay",
        "Можно рубить", "Được phép chặt",
        "Не трогай", "Đừng đụng vào",
        "Отдай", "Đưa đây",
        "Пусть лежит", "Để đó đi",
        "Сейчас покажу", "Để tôi chỉ cho",
        "Ставь где хочешь", "Đặt ở đâu tùy bạn",
        "Сходи в шахту", "Đi vào hầm mỏ đi",
        "Найди еды", "Tìm đồ ăn đi",
        "Поймай рыбы", "Đi câu cá đi",
        "Попросить…", "Nhờ…",
        "Попросить…/Добудь дерева", "Nhờ…/Lấy gỗ đi",
        "Провожу", "Tôi sẽ đi cùng",
        "Пока так", "Tạm thời vậy",
        "Пока кулаками", "Tạm thời đánh tay không",
        "Не надо", "Không cần đâu",
        "Хватит", "Thôi đủ rồi",
        "Пойдёт после дождя", "Đợi hết mưa rồi đi",
        "Идёт дождь", "Đang mưa",
        "Нужна удочка", "Cần cần câu",
        "Рядом нет воды", "Gần đây không có nước",
        "Дома нет", "Không có nhà",
        "Кровать не в доме", "Giường không nằm trong nhà",
        "Мы глубоко в шахте", "Chúng ta đang sâu trong hầm mỏ",
        "Сначала выйдите из шахты", "Ra khỏi hầm mỏ trước đã",
        "Ничего не делает", "Không làm gì cả",
        "Сначала вернитесь к дому", "Quay về nhà trước đã",
        "Сначала ты, потом Боря", "Bạn trước, rồi Borya sau",
        "Сначала проводи Борю", "Đưa Borya về trước đã",
        "Сначала покажи место", "Chỉ chỗ cho tôi trước đã",
        "Сначала ответь Боре", "Trả lời Borya trước đã",
        "Сначала докажи, что ты не лентяй", "Chứng minh bạn không lười đã",
        "Сначала выучи «Рыбалку»", "Học «Câu cá» trước đã",
        "Сначала покажи, как ты умеешь", "Cho tôi thấy bạn làm được gì đã",
        "Сначала сам хоть что-нибудь сделай", "Tự làm được gì đó trước đã",
        "Начни сам, просьбы подождут", "Tự làm đi, việc nhờ để sau",
        "Ты тут главный, вот и начни", "Bạn là người chỉ huy mà, bắt đầu đi",
        "Руки есть? Вот и начни", "Có tay mà, bắt đầu đi",
        "Только пришёл, а уже просишь?", "Vừa đến đã nhờ rồi à?",
        "Хоть пару минут без просьб", "Ít nhất vài phút đừng nhờ vả",
        "Пару минут поиграй сам", "Tự chơi một lúc đi",
        "Отстань от Бори, он и так уже это делает", "Đừng làm phiền Borya, cậu ấy đang làm rồi",
        "Боря и так рядом", "Borya đang ở đây rồi",
        "Боря и так уже это делает", "Borya đang làm rồi",
        "Боря пока посмотрит, как ты сам", "Borya sẽ xem bạn tự làm trước",
        "Боря ранен", "Borya bị thương",
        "Боря спит", "Borya đang ngủ",
        "Боря в обмороке", "Borya đang bất tỉnh",
        "Боря замурован", "Borya bị bít kín",
        "Боря устал", "Borya mệt rồi",
        "Боря без сил", "Borya kiệt sức",
        "Боря злится", "Borya đang giận",
        "Бори рядом нет", "Borya không ở gần",
        "У Бори нет руды", "Borya không có quặng",
        "У Бори нет кирки", "Borya không có cuốc",
        "Она и так его", "Nó đã có rồi",
        "Подойди к нему", "Đến chỗ nó đi"
        };
        for (int i = 0; i < пары.length; i += 2) {
            VI.put(пары[i], пары[i + 1]);
        }
    }

    private WheelText() {
    }

    public static String returnToPlayer() {
        return "vi".equals(Settings.get().language())
            ? "D\u1eebng m\u1ecdi vi\u1ec7c v\u00e0 v\u1ec1 \u0111\u00e2y"
            : "\u041e\u0442\u043c\u0435\u043d\u0438 \u0432\u0441\u0435 \u0434\u0435\u043b\u0430 \u0438 \u0432\u0435\u0440\u043d\u0438\u0441\u044c \u043a\u043e \u043c\u043d\u0435";
    }

    public static String t(String ru) {
        if (!"vi".equals(Settings.get().language())) {
            return ru;
        }
        return VI.getOrDefault(ru, ru);
    }
}
