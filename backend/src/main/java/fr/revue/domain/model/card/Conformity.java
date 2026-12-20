package fr.revue.domain.model.card;

public enum Conformity {
    CONFORM,
    MINOR_DEVIATION,
    MAJOR_DEVIATION;

    public static Conformity of(Deviation deviation) {
        if (deviation.isNone()) {
            return CONFORM;
        }
        if (deviation.isWithinTolerance()) {
            return MINOR_DEVIATION;
        }
        return MAJOR_DEVIATION;
    }
}
