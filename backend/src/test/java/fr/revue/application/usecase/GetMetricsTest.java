package fr.revue.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.model.card.Metric;
import org.junit.jupiter.api.Test;

class GetMetricsTest {

    @Test
    void lists_every_available_metric() {
        assertThat(new GetMetrics().execute()).containsExactly(Metric.values());
    }
}
