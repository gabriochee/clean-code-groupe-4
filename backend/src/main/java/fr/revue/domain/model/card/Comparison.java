package fr.revue.domain.model.card;

public enum Comparison {
    AT_LEAST {
        @Override
        public boolean isRespected(Measure measure, Threshold threshold) {
            return measure.value().compareTo(threshold.value()) >= 0;
        }
    },
    AT_MOST {
        @Override
        public boolean isRespected(Measure measure, Threshold threshold) {
            return measure.value().compareTo(threshold.value()) <= 0;
        }
    };

    public abstract boolean isRespected(Measure measure, Threshold threshold);
}
