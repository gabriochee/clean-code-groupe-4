package fr.revue.infrastructure.web.evaluation;

import fr.revue.application.usecase.GetMetrics;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MetricController {

    private final GetMetrics getMetrics;

    public MetricController(GetMetrics getMetrics) {
        this.getMetrics = getMetrics;
    }

    @GetMapping("/metrics")
    public List<MetricResponse> metrics() {
        return getMetrics.execute().stream().map(MetricResponse::fromDomain).toList();
    }
}
