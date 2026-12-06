package net.donila.friend.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class GuiLanguage {
    private static volatile String language = "ru";

    private GuiLanguage() {}

    public static void set(String value) {
        language = "vi".equalsIgnoreCase(value) ? "vi" : "ru";
    }

    public static String get() {
        return language;
    }

    public static boolean isVietnamese() {
        return "vi".equals(language);
    }

    public static String skillsTitle() {
        return isVietnamese() ? "Kỹ năng của Borya" : "Навыки Бори";
    }

    public static String languageButton() {
        return isVietnamese() ? "Ngôn ngữ" : "Язык";
    }

    public static String wheelChosen(String text) {
        return isVietnamese() ? "Đã chọn: " + text : "Выбрано: " + text;
    }

    public static String wheelBack() {
        return isVietnamese() ? "‹ quay lại" : "‹ назад";
    }

    public static String houseMode(int mode) {
        if (!isVietnamese()) {
            return switch (mode) {
                case 1 -> "[дом] поставленное игроком";
                case 2 -> "[дом] примерная зона";
                default -> "[дом] скрыто";
            };
        }
        return switch (mode) {
            case 1 -> "[nhà] do người chơi đặt";
            case 2 -> "[nhà] vùng ước tính";
            default -> "[nhà] đã ẩn";
        };
    }

    public static String whereHe() {
        return isVietnamese() ? "Ở đâu:" : "Где он:";
    }

    public static String whatDoes() {
        return isVietnamese() ? "Đang làm gì:" : "Что делает:";
    }

    public static String needs() {
        return isVietnamese() ? "Cần:" : "Ему нужно:";
    }

    public static String blocksLabel() {
        return isVietnamese() ? "Khối" : "Блоки";
    }

    public static String inHand() {
        return isVietnamese() ? "trên tay" : "в руке";
    }

    public static String armorLabel() {
        return isVietnamese() ? "giáp" : "броня";
    }

    public static String blocksAway(int n, boolean one) {
        if (isVietnamese()) {
            return "cách bạn " + n + " khối";
        }
        return "в " + n + (one ? " блоке" : " блоках") + " от тебя";
    }

    public static String done() {
        return isVietnamese() ? "Xong" : "Готово";
    }

    public static String branchName(String id) {
        if (isVietnamese()) {
            return switch (id) {
                case "borya" -> "Borya";
                case "mine" -> "Khai mỏ";
                case "herd" -> "Chăn nuôi";
                case "garden" -> "Làm vườn";
                case "fight" -> "Chiến đấu";
                case "friend" -> "Tình bạn";
                case "build" -> "Xây dựng";
                default -> id;
            };
        }
        return switch (id) {
            case "borya" -> "Боря";
            case "mine" -> "Шахта";
            case "herd" -> "Животноводство";
            case "garden" -> "Садовничество";
            case "fight" -> "Бой";
            case "friend" -> "Дружба";
            case "build" -> "Строительство";
            default -> id;
        };
    }

    public static String points(int count) {
        return isVietnamese() ? "Điểm kỹ năng: " + count : "Очки: " + count;
    }

    public static String branchRow(String branch, int row, String fallback) {
        if ("borya".equals(branch)) {
            String[] vi = {"Công cụ", "Nhanh nhẹn", "Sức bền", "Túi đồ"};
            String[] ru = {"Инструменты", "Ловкость", "Выносливость", "Инвентарь"};
            if (row >= 0 && row < vi.length) return isVietnamese() ? vi[row] : ru[row];
        }
        return fallback;
    }

    public static String skillName(String branch, String id, String fallback) {
        if (!"borya".equals(branch)) return fallback;
        if (isVietnamese()) {
            return switch (id) {
                case "и1", "и2", "и3", "и4", "и5" -> fallback;
                case "бой" -> "Chiến đấu";
                case "шахта" -> "Khai mỏ";
                case "добыча" -> "Chế tạo";
                case "фонарик" -> "Không sợ bóng tối";
                case "грядка" -> "Làm vườn";
                case "звери" -> "Chăn nuôi";
                case "удача" -> "May mắn";
                case "сила" -> "Sức mạnh";
                case "быстро" -> "Nhanh nhẹn";
                case "долгожитель" -> "Dẻo dai";
                case "улов" -> "Mẻ cá bội thu";
                case "защита" -> "Lông dày";
                case "подарки" -> "Hào phóng";
                case "рыбалка" -> "Câu cá";
                case "дозор" -> "Tuần tra ban đêm";
                default -> fallback;
            };
        }
        return switch (id) {
            case "и1" -> "Деревянные инструменты";
            case "и2" -> "Каменные и золотые инструменты";
            case "и3" -> "Железные инструменты";
            case "и4" -> "Алмазные инструменты";
            case "и5" -> "Незеритовые инструменты";
            case "бой" -> "Бой";
            case "шахта" -> "Шахта";
            case "добыча" -> "Ремесло";
            case "фонарик" -> "Не боится темноты";
            case "грядка" -> "Садоводство";
            case "звери" -> "Животноводство";
            case "удача" -> "Удача";
            case "сила" -> "Сила";
            case "быстро" -> "Проворство";
            case "долгожитель" -> "Выносливость";
            case "улов" -> "Богатый улов";
            case "защита" -> "Густая шерсть";
            case "подарки" -> "Щедрость";
            case "рыбалка" -> "Рыбалка";
            case "дозор" -> "Ночной дозор";
            default -> fallback;
        };
    }

    public static String skillDescription(String branch, String id, String fallback) {
        if (!"borya".equals(branch)) return fallback;
        if (isVietnamese()) {
            return switch (id) {
                case "и1", "и2", "и3", "и4", "и5" -> fallback;
                case "бой" -> "Học cách chiến đấu. Mở nhánh Chiến đấu.";
                case "шахта" -> "Đi xuống mỏ cùng bạn.";
                case "добыча" -> "Tự chế tạo vật dụng cho mình.";
                case "фонарик" -> "Borya không còn sợ hãi khi ở trong mỏ và ban đêm.";
                case "грядка" -> "Borya làm việc ngoài vườn nhanh hơn.";
                case "звери" -> "Borya cho động vật ăn nhanh hơn.";
                case "удача" -> "Tăng thêm một cấp may mắn khi khai mỏ.";
                case "сила" -> "Borya đánh và đào mạnh hơn.";
                case "быстро" -> "Borya di chuyển nhanh hơn.";
                case "долгожитель" -> "Tăng thêm 4 tim vào lượng máu tối đa.";
                case "улов" -> "Mỗi cấp độ, Borya mang về hai con cá.";
                case "защита" -> "Borya nhận ít hơn 25% sát thương.";
                case "подарки" -> "Borya tặng quà thường xuyên gấp đôi.";
                case "рыбалка" -> "Borya học cách câu cá và mang cá về cho bạn.";
                case "дозор" -> "Ban đêm, Borya đi tuần quanh nhà và xua đuổi quái vật thù địch. Khi bạn đi ngủ, cậu ấy cũng trở về giường của mình.";
                default -> fallback;
            };
        }
        return switch (id) {
            case "и1" -> "Использует деревянные инструменты для работы.";
            case "и2" -> "Использует каменные и золотые инструменты для работы.";
            case "и3" -> "Использует железные инструменты для работы.";
            case "и4" -> "Использует алмазные инструменты для работы.";
            case "и5" -> "Использует незеритовые инструменты для работы.";
            case "бой" -> "Учится сражаться. Открывает ветку «Бой».";
            case "шахта" -> "Отправляется с вами в шахту.";
            case "добыча" -> "Самостоятельно создаёт для себя полезные вещи.";
            case "фонарик" -> "Боря больше не боится шахты и темноты.";
            case "грядка" -> "Боря быстрее работает в саду.";
            case "звери" -> "Боря быстрее кормит животных.";
            case "удача" -> "Даёт дополнительный уровень удачи при добыче.";
            case "сила" -> "Боря наносит больше урона и быстрее добывает блоки.";
            case "быстро" -> "Боря передвигается быстрее.";
            case "долгожитель" -> "Увеличивает максимальное здоровье на 4 сердца.";
            case "улов" -> "За один уровень Боря приносит две рыбы.";
            case "защита" -> "Боря получает на 25% меньше урона.";
            case "подарки" -> "Боря дарит подарки в два раза чаще.";
            case "рыбалка" -> "Боря учится рыбачить и приносит вам рыбу.";
            case "дозор" -> "Ночью Боря патрулирует территорию вокруг дома и прогоняет враждебных мобов. Когда вы ложитесь спать, он возвращается в свою кровать.";
            default -> fallback;
        };
    }

    public static String emptySkillTitle(String row, int tier) {
        return isVietnamese() ? row + " — cấp " + tier : row + " — уровень " + tier;
    }

    public static String emptySkillDescription() {
        return isVietnamese() ? "Nội dung sẽ được quyết định sau." : "Содержание будет определено позже.";
    }

    public static String opened() {
        return isVietnamese() ? "Đã mở khóa" : "Открыто";
    }

    public static String prerequisite(String name) {
        return isVietnamese() ? "Trước tiên: " + name : "Сначала: " + name;
    }

    public static String available() {
        return isVietnamese() ? "Có thể mở khóa — cần một điểm kỹ năng" : "Можно взять — нужно очко";
    }

    public static String needPoint(String reason) {
        return isVietnamese() ? "Cần một điểm kỹ năng — " + reason : "Нужно очко — " + reason;
    }

    public static String reasonForPoint(String branch) {
        if (isVietnamese()) {
            return switch (branch) {
                case "build" -> "hoàn thành một công trình";
                case "friend" -> "ở cạnh Borya";
                case "garden" -> "làm việc ngoài vườn";
                case "herd" -> "cho động vật ăn";
                default -> "kiếm điểm bằng hoạt động của nhánh này";
            };
        }
        return switch (branch) {
            case "build" -> "построить сооружение";
            case "friend" -> "побыть рядом с Борей";
            case "garden" -> "поработать в саду";
            case "herd" -> "покормить животных";
            default -> "заработать очки занятиями этой ветки";
        };
    }

    public static String independentRows() {
        return isVietnamese()
            ? "Các hàng độc lập — bạn có thể bắt đầu từ bất kỳ hàng nào."
            : "Ряды независимы — любой можно начинать первым.";
    }

    public static String availableSuffix() {
        return isVietnamese() ? " của bạn" : " — ваше очко";
    }

    public static String availableSuffix2() {
        return isVietnamese() ? ". Cúi xuống nào" : ". Наклонитесь!";
    }
}
