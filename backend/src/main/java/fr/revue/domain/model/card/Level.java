package fr.revue.domain.model.card;

public enum Level {
    LEVEL_1(1),
    LEVEL_2(2),
    LEVEL_3(3),
    LEVEL_4(5),
    LEVEL_5(8),
    LEVEL_6(13),
    STABILIZED(Level.NOT_REVIEWED_ANYMORE);

    private static final int NOT_REVIEWED_ANYMORE = 0;

    private final int reviewIntervalInDays;

    Level(int reviewIntervalInDays) {
        this.reviewIntervalInDays = reviewIntervalInDays;
    }

    public static Level initial() {
        return LEVEL_1;
    }

    public int reviewIntervalInDays() {
        if (isStabilized()) {
            throw new IllegalStateException("A stabilized card is not reviewed anymore");
        }
        return reviewIntervalInDays;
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
