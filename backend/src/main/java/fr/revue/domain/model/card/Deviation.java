package fr.revue.domain.model.card;

import java.math.BigDecimal;
import java.math.MathContext;

public record Deviation(BigDecimal rate) {

    private static final BigDecimal MINOR_DEVIATION_TOLERANCE = new BigDecimal("0.20");

    public Deviation {
        if (rate == null || rate.signum() < 0) {
            throw new IllegalArgumentException("Deviation rate must be positive or zero");
        }
    }

    public static Deviation none() {
        return new Deviation(BigDecimal.ZERO);
    }

    public static Deviation between(Measure measure, Threshold threshold) {
        BigDecimal gap = measure.value().subtract(threshold.value()).abs();
        return new Deviation(gap.divide(threshold.value(), MathContext.DECIMAL64));
    }

    public boolean isNone() {
        return rate.signum() == 0;
    }

    public boolean isWithinTolerance() {
        return rate.compareTo(MINOR_DEVIATION_TOLERANCE) <= 0;
    }
}
