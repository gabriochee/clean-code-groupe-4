package fr.revue.domain.model.card;

public enum Level {
    LEVEL_1,
    LEVEL_2,
    LEVEL_3,
    LEVEL_4,
    LEVEL_5,
    LEVEL_6,
    STABILIZED;

    public static Level initial() {
        return LEVEL_1;
    }

    public Level promote() {
        if (isStabilized()) {
            return this;
        }
        return values()[ordinal() + 1];
    }

    public Level demote() {
        if (this == LEVEL_1 || isStabilized()) {
            return this;
        }
        return values()[ordinal() - 1];
    }

    public boolean isStabilized() {
        return this == STABILIZED;
    }
}
