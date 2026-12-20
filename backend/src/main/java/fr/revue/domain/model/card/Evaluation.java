package fr.revue.domain.model.card;

public record Evaluation(
        Measure measure,
        Threshold threshold,
        Comparison comparison,
        Deviation deviation,
        Conformity conformity) {

    public static Evaluation of(Metric metric, Threshold threshold, Measure measure) {
        Deviation deviation = metric.isRespected(measure, threshold)
                ? Deviation.none()
                : Deviation.between(measure, threshold);
        return new Evaluation(measure, threshold, metric.comparison(), deviation, Conformity.of(deviation));
    }
}
