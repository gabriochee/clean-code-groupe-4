package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EvaluationTest {

    @ParameterizedTest
    @CsvSource({
            "10, 0, CONFORM",
            "5, 0, CONFORM",
            "12, 0.2, MINOR_DEVIATION",
            "13, 0.3, MAJOR_DEVIATION"
    })
    void a_maximum_metric_is_conform_up_to_the_threshold(
            String measure, String expectedRate, Conformity expectedConformity) {
        Evaluation evaluation = evaluate(Metric.CYCLOMATIC_COMPLEXITY, "10", measure);

        assertThat(evaluation.deviation().rate()).isEqualByComparingTo(expectedRate);
        assertThat(evaluation.conformity()).isEqualTo(expectedConformity);
    }

    @ParameterizedTest
    @CsvSource({
            "80, 0, CONFORM",
            "95, 0, CONFORM",
            "70, 0.125, MINOR_DEVIATION",
            "60, 0.25, MAJOR_DEVIATION"
    })
    void a_minimum_metric_is_conform_from_the_threshold(
            String measure, String expectedRate, Conformity expectedConformity) {
        Evaluation evaluation = evaluate(Metric.TEST_COVERAGE, "80", measure);

        assertThat(evaluation.deviation().rate()).isEqualByComparingTo(expectedRate);
        assertThat(evaluation.conformity()).isEqualTo(expectedConformity);
    }

    @Test
    void keeps_the_compared_values_for_display() {
        Evaluation evaluation = evaluate(Metric.TEST_COVERAGE, "80", "70");

        assertThat(evaluation.measure().value()).isEqualByComparingTo("70");
        assertThat(evaluation.threshold().value()).isEqualByComparingTo("80");
        assertThat(evaluation.comparison()).isEqualTo(Comparison.AT_LEAST);
    }

    private static Evaluation evaluate(Metric metric, String threshold, String measure) {
        return Evaluation.of(
                metric,
                new Threshold(new BigDecimal(threshold)),
                new Measure(new BigDecimal(measure)));
    }
}
