package fr.revue.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.revue.domain.exception.InvalidInputException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Comparison;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.model.review.Conformity;
import fr.revue.domain.model.review.Evaluation;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EvaluationPolicyTest {

    private static final ModulePath MODULE = new ModulePath("src/order/OrderService.ts");
    private static final Threshold THRESHOLD = new Threshold(new BigDecimal("10"));

    private final EvaluationPolicy policy = new EvaluationPolicy();

    @ParameterizedTest
    @CsvSource({"10", "9", "0"})
    void an_at_most_measure_within_the_threshold_is_conform_without_deviation(String measure) {
        Evaluation evaluation = policy.evaluate(cardWith(Metric.CYCLOMATIC_COMPLEXITY), new BigDecimal(measure));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.CONFORM);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @ParameterizedTest
    @CsvSource({"10", "15"})
    void an_at_least_measure_reaching_the_threshold_is_conform_without_deviation(String measure) {
        Evaluation evaluation = policy.evaluate(cardWith(Metric.TEST_COVERAGE), new BigDecimal(measure));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.CONFORM);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void a_deviation_up_to_20_percent_included_is_minor() {
        Evaluation evaluation = policy.evaluate(cardWith(Metric.CYCLOMATIC_COMPLEXITY), new BigDecimal("12"));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MINOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.2");
    }

    @Test
    void a_deviation_strictly_above_20_percent_is_major() {
        Evaluation evaluation = policy.evaluate(cardWith(Metric.CYCLOMATIC_COMPLEXITY), new BigDecimal("12.01"));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.201");
    }

    @Test
    void the_deviation_of_an_at_least_metric_is_measured_below_the_threshold() {
        Evaluation evaluation = policy.evaluate(cardWith(Metric.TEST_COVERAGE), new BigDecimal("8"));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MINOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.2");
    }

    @Test
    void a_measure_far_below_an_at_least_threshold_is_a_major_deviation() {
        Evaluation evaluation = policy.evaluate(cardWith(Metric.TEST_COVERAGE), BigDecimal.ZERO);

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void the_evaluation_exposes_the_measure_and_what_it_was_compared_to() {
        Evaluation evaluation = policy.evaluate(cardWith(Metric.FUNCTION_LENGTH), new BigDecimal("12"));

        assertThat(evaluation.measuredValue()).isEqualByComparingTo("12");
        assertThat(evaluation.threshold()).isEqualByComparingTo("10");
        assertThat(evaluation.comparison()).isEqualTo(Comparison.AT_MOST);
    }

    @Test
    void a_negative_measure_is_rejected() {
        Card card = cardWith(Metric.CYCLOMATIC_COMPLEXITY);

        assertThatThrownBy(() -> policy.evaluate(card, new BigDecimal("-1")))
                .isInstanceOf(InvalidInputException.class);
    }

    private static Card cardWith(Metric metric) {
        return Card.create(MODULE, metric, THRESHOLD, Set.of());
    }
}
