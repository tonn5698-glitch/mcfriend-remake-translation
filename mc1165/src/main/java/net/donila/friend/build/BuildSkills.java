package net.donila.friend.build;

import net.donila.friend.skills.OpenSkills;

/** Узлы отдельной ветки «Строительство». */
public final class BuildSkills {
    public static final String ВЕТКА = "build";
    public static final String СТРОИТЕЛЬ = "oak_log";
    public static final String СКОРОСТЬ = "bricks";
    public static final String САМ = "iron_pickaxe";
    public static final String СКЛАД = "chest";
    public static final int[] ПОРЯДОК = new int[]{0, 1, 2, 3, 4};

    private BuildSkills() {
    }

    public static boolean есть(String id) {
        return OpenSkills.открыт(ВЕТКА, id);
    }

    public static boolean сам() {
        return есть(САМ);
    }

    public static boolean скорость() {
        return есть(СКОРОСТЬ);
    }

    public static boolean склад() {
        return есть(СКЛАД);
    }
}
