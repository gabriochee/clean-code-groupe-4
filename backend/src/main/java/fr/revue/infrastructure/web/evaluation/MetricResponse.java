package fr.revue.infrastructure.web.evaluation;

import fr.revue.domain.model.card.Comparison;
import fr.revue.domain.model.card.Metric;

public record MetricResponse(Metric code, String label, String unit, Comparison comparison) {

    public static MetricResponse fromDomain(Metric metric) {
        return new MetricResponse(metric, metric.label(), metric.unit(), metric.comparison());
    }
}
