/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.skills.BoryaSkills;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

@Environment(value=EnvType.CLIENT)
final class Branches {
    static final Set<String> ЗАБАГОВАНЫ;
    static final String ЗАБАГОВАНО = "Tính năng đang được hoàn thiện";
    static final int ЗАБАГОВАНО_ЦВЕТ = 0xFF5555;
    private static final String[] МАТЕРИАЛ;
    private static final String[] ЧЕМ;
    private static final Item[][] ИНСТРУМЕНТЫ;
    static final Ветка БОРЯ;

    private Branches() {
    }

    static {
        int[][] пустые;
        ЗАБАГОВАНЫ = Set.of("шахта", "добыча");
        МАТЕРИАЛ = new String[]{"Gỗ", "Đá và vàng", "Sắt", "Kim cương", "Netherite"};
        ЧЕМ = new String[]{"bằng gỗ", "bằng đá và vàng", "bằng sắt", "bằng kim cương", "bằng Netherite"};
        ИНСТРУМЕНТЫ = new Item[][]{{Items.WOODEN_AXE, Items.WOODEN_SHOVEL, Items.WOODEN_HOE}, {Items.STONE_AXE, Items.STONE_SHOVEL, Items.STONE_HOE}, {Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE}, {Items.DIAMOND_AXE, Items.DIAMOND_SHOVEL, Items.DIAMOND_HOE}, {Items.NETHERITE_AXE, Items.NETHERITE_SHOVEL, Items.NETHERITE_HOE}};
        ArrayList<Узел> узлы = new ArrayList<Узел>();
        for (int i = 0; i < 5; ++i) {
            Item[] и = ИНСТРУМЕНТЫ[i];
            узлы.add(new Узел("и" + (i + 1), 0, i + 1, Вид.МОЖНО, new ItemStack((ItemConvertible)и[0]), -1.0f, -2.0f, -11.0f, 13.0f, List.of(new Веер(new ItemStack((ItemConvertible)и[1]), -38.0f), new Веер(new ItemStack((ItemConvertible)и[2]), 38.0f)), true, Знак.НИЧЕГО, МАТЕРИАЛ[i] + " công cụ", "Sử dụng công cụ " + ЧЕМ[i] + " để làm việc.", null));
        }
        узлы.add(new Узел("бой", 1, 1, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.IRON_SWORD), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Chiến đấu", "Học cách chiến đấu. Mở nhánh Chiến đấu.", null));
        узлы.add(new Узел("шахта", 1, 2, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.LANTERN), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Khai mỏ", "Đi xuống mỏ cùng bạn.", null));
        узлы.add(new Узел("добыча", 1, 4, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.CRAFTING_TABLE), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Chế tạo", "Tự chế tạo vật dụng cho mình.", null));
        // Раньше здесь были семь пустых узлов «?» с подсказкой «что здесь будет — решим».
        // Теперь это настоящие навыки с эффектами.
        узлы.add(new Узел(BoryaSkills.ФОНАРИК, 1, 5, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.LANTERN), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Không sợ bóng tối", "Borya không còn sợ hãi khi ở trong mỏ và ban đêm.", null));
        узлы.add(new Узел(BoryaSkills.ГРЯДКА, 2, 1, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.WOODEN_HOE), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Làm vườn", "Borya làm việc ngoài vườn nhanh hơn.", null));
        узлы.add(new Узел(BoryaSkills.ЗВЕРИ, 2, 3, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.WHEAT), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Chăn nuôi", "Borya cho động vật ăn nhanh hơn.", null));
        узлы.add(new Узел(BoryaSkills.УДАЧА, 2, 5, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.RABBIT_FOOT), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "May mắn", "Tăng thêm một cấp may mắn khi khai mỏ.", null));
        узлы.add(new Узел(BoryaSkills.СИЛА, 3, 2, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.IRON_SWORD), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Sức mạnh", "Borya đánh và đào mạnh hơn.", null));
        узлы.add(new Узел(BoryaSkills.БЫСТРО, 3, 3, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.FEATHER), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Nhanh nhẹn", "Borya di chuyển nhanh hơn.", null));
        узлы.add(new Узел(BoryaSkills.ДОЛГОЖИТЕЛЬ, 3, 5, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.GOLDEN_APPLE), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Dẻo dai", "Tăng thêm 4 tim vào lượng máu tối đa.", null));
        узлы.add(new Узел(BoryaSkills.УЛОВ, 1, 3, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.COD), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Mẻ cá bội thu", "Borya mang về hai con cá sau mỗi lần câu.", null));
        узлы.add(new Узел(BoryaSkills.ЗАЩИТА, 3, 1, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.IRON_CHESTPLATE), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Lông dày", "Borya nhận ít hơn 25% sát thương.", null));
        узлы.add(new Узел(BoryaSkills.ПОДАРКИ, 3, 4, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.POPPY), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Hào phóng", "Borya tặng quà thường xuyên gấp đôi.", null));
        узлы.add(new Узел(BoryaSkills.РЫБАЛКА, 2, 2, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.FISHING_ROD), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Câu cá", "Borya học cách câu cá và mang cá về cho bạn.", null));
        узлы.add(new Узел(BoryaSkills.ДОЗОР, 2, 4, Вид.МОЖНО, new ItemStack((ItemConvertible)Items.SHIELD), -1.0f, -2.0f, -11.0f, 13.0f, List.of(), true, Знак.НИЧЕГО, "Tuần tra ban đêm", "Ban đêm, Borya đi tuần quanh nhà và xua đuổi quái vật thù địch. Khi bạn đi ngủ, cậu ấy cũng trở về giường của mình.", null));
        БОРЯ = new Ветка("borya", "Borya", McFriend.id("textures/gui/skills/branch_borya.png"), List.copyOf(узлы), List.of("Công cụ", "Nhanh nhẹn", "Sức bền", "Túi đồ"), Set.of());
    }

    @Environment(value=EnvType.CLIENT)
    record Узел(String id, int ряд, int ст, Вид вид, ItemStack значок, float sx, float sy, float рукX, float рукY, List<Веер> веер, boolean место, Знак знак, String имя, String что, Identifier иконка) {
    }

    @Environment(value=EnvType.CLIENT)
    static enum Вид {
        ЕСТЬ,
        МОЖНО,
        ПУСТО;

    }

    @Environment(value=EnvType.CLIENT)
    record Веер(ItemStack что, float угол) {
    }

    @Environment(value=EnvType.CLIENT)
    static enum Знак {
        НИЧЕГО,
        КРИТ,
        ВЗМАХ;

    }

    @Environment(value=EnvType.CLIENT)
    record Ветка(String id, String название, Identifier окно, List<Узел> узлы, List<String> ряды, Set<Integer> безСвязей) {
    }
}

