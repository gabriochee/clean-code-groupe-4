package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MetricTest {

    private static final Threshold THRESHOLD = new Threshold(new BigDecimal("80"));

    @Test
    void test_coverage_must_reach_the_threshold() {
        assertThat(Metric.TEST_COVERAGE.comparison()).isEqualTo(Comparison.AT_LEAST);
    }

    @ParameterizedTest
    @EnumSource(value = Metric.class, names = "TEST_COVERAGE", mode = EnumSource.Mode.EXCLUDE)
    void other_metrics_must_not_exceed_the_threshold(Metric metric) {
        assertThat(metric.comparison()).isEqualTo(Comparison.AT_MOST);
    }

    @Test
    void evaluates_a_measure_with_its_own_comparison() {
        Measure measure = new Measure(new BigDecimal("85"));

        assertThat(Metric.TEST_COVERAGE.isRespected(measure, THRESHOLD)).isTrue();
        assertThat(Metric.DUPLICATION_RATE.isRespected(measure, THRESHOLD)).isFalse();
    }

    @ParameterizedTest
    @EnumSource(Metric.class)
    void every_metric_has_a_label(Metric metric) {
        assertThat(metric.label()).isNotBlank();
    }
}
