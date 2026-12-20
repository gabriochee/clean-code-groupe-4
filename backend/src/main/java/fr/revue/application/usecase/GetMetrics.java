package fr.revue.application.usecase;

import fr.revue.domain.model.card.Metric;
import java.util.List;

public class GetMetrics {

    public List<Metric> execute() {
        return List.of(Metric.values());
    }
}
