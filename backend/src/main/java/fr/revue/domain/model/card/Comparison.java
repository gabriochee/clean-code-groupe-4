package fr.revue.domain.model.card;

import java.math.BigDecimal;

public enum Comparison {
    AT_LEAST {
        @Override
        public boolean isRespected(BigDecimal measure, Threshold threshold) {
            return measure.compareTo(threshold.value()) >= 0;
        }
    },
    AT_MOST {
        @Override
        public boolean isRespected(BigDecimal measure, Threshold threshold) {
            return measure.compareTo(threshold.value()) <= 0;
        }
    };

    public abstract boolean isRespected(BigDecimal measure, Threshold threshold);
}
