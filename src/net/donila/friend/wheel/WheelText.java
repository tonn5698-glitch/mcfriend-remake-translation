package net.donila.friend.wheel;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.mind.Settings;

/** Тексты ответов колеса на языке из config (language). Ключ — русский оригинал. */
public final class WheelText {
    private static final Map<String, String> VI = new HashMap<>();
    private static final Map<String, String> EN = new HashMap<>();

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
        "Да", "Có",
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
        String[] english = {
        "Иди за мной", "Follow me",
        "Можешь не ходить за мной", "You can stop following me",
        "Иди домой", "Go home",
        "Иди к этому блоку", "Go to this block",
        "Лутай данж и неси лут", "Loot the dungeon and bring it back",
        "Отдай мне руду", "Give me the ore",
        "Разбудить Борю", "Wake Borya",
        "Это твоя кровать", "This is your bed",
        "Это тебе", "This is for you",
        "Пошли", "Let's go",
        "Нет", "No",
        "Да", "Yes",
        "Добудь дерева", "Get some wood",
        "Руби руками", "Chop it by hand",
        "Можно рубить", "You can chop it",
        "Не трогай", "Don't touch it",
        "Отдай", "Give it to me",
        "Пусть лежит", "Leave it there",
        "Сейчас покажу", "I'll show you",
        "Ставь где хочешь", "Place it wherever you want",
        "Сходи в шахту", "Go to the mine",
        "Найди еды", "Find some food",
        "Поймай рыбы", "Catch some fish",
        "Попросить…", "Ask…",
        "Попросить…/Добудь дерева", "Ask…/Get some wood",
        "Провожу", "I'll escort you",
        "Пока так", "That's enough for now",
        "Пока кулаками", "Use your fists for now",
        "Не надо", "Don't",
        "Хватит", "That's enough",
        "Пойдёт после дождя", "Go after the rain",
        "Идёт дождь", "It's raining",
        "Нужна удочка", "A fishing rod is needed",
        "Рядом нет воды", "There is no water nearby",
        "Дома нет", "There is no home",
        "Кровать не в доме", "The bed isn't inside the house",
        "Мы глубоко в шахте", "We're deep in the mine",
        "Сначала выйдите из шахты", "Leave the mine first",
        "Ничего не делает", "Doing nothing",
        "Сначала вернитесь к дому", "Return home first",
        "Сначала ты, потом Боря", "You first, then Borya",
        "Сначала проводи Борю", "Escort Borya first",
        "Сначала покажи место", "Show me the place first",
        "Сначала ответь Боре", "Answer Borya first",
        "Сначала докажи, что ты не лентяй", "Prove you're not lazy first",
        "Сначала выучи «Рыбалку»", "Learn Fishing first",
        "Сначала покажи, как ты умеешь", "Show me what you can do first",
        "Сначала сам хоть что-нибудь сделай", "Do something yourself first",
        "Начни сам, просьбы подождут", "Start yourself; requests can wait",
        "Ты тут главный, вот и начни", "You're in charge here, so you start",
        "Руки есть? Вот и начни", "You've got hands, so get started",
        "Только пришёл, а уже просишь?", "You just got here and you're already asking?",
        "Хоть пару минут без просьб", "A few minutes without requests, please",
        "Пару минут поиграй сам", "Play on your own for a few minutes",
        "Отстань от Бори, он и так уже это делает", "Leave Borya alone; he's already doing that",
        "Боря и так рядом", "Borya is already nearby",
        "Боря и так уже это делает", "Borya is already doing that",
        "Боря пока посмотрит, как ты сам", "Borya will watch you do it yourself for now",
        "Боря ранен", "Borya is injured",
        "Боря спит", "Borya is sleeping",
        "Боря в обмороке", "Borya is unconscious",
        "Боря замурован", "Borya is trapped",
        "Боря устал", "Borya is tired",
        "Боря без сил", "Borya is exhausted",
        "Боря злится", "Borya is angry",
        "Бори рядом нет", "Borya isn't nearby",
        "У Бори нет руды", "Borya has no ore",
        "У Бори нет кирки", "Borya has no pickaxe",
        "Она и так его", "It's already his",
        "Подойди к нему", "Go over to him"
        };
        for (int i = 0; i < english.length; i += 2) {
            EN.put(english[i], english[i + 1]);
        }
    }

    private WheelText() {
    }

    public static String returnToPlayer() {
        String language = Settings.get().language();
        if (language != null && language.startsWith("vi")) return "Dừng mọi việc và về đây";
        if (language != null && language.startsWith("en")) return "Cancel your tasks and come back";
        return "Отмени все дела и вернись ко мне";
    }

    public static String t(String ru) {
        String language = Settings.get().language();
        if (language != null && language.startsWith("vi")) return VI.getOrDefault(ru, ru);
        if (language != null && language.startsWith("en")) return EN.getOrDefault(ru, ru);
        return ru;
    }
}
