package net.donila.friend.skills;

/** Дополнительные апгрейды внутри веток «Дружба», «Садовничество», «Животноводство». */
public final class BranchPerks {
    private BranchPerks() {
    }

    public static boolean есть(String ветка, String id) {
        return OpenSkills.открыт(ветка, id);
    }
}
