package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ComparisonTest {

    private static final Threshold THRESHOLD = new Threshold(new BigDecimal("10"));

    @ParameterizedTest
    @CsvSource({"9.99, false", "10, true", "10.01, true"})
    void at_least_is_respected_when_the_measure_reaches_the_threshold(String measure, boolean expected) {
        boolean respected = Comparison.AT_LEAST.isRespected(new Measure(new BigDecimal(measure)), THRESHOLD);

        assertThat(respected).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"9.99, true", "10, true", "10.01, false"})
    void at_most_is_respected_when_the_measure_does_not_exceed_the_threshold(String measure, boolean expected) {
        boolean respected = Comparison.AT_MOST.isRespected(new Measure(new BigDecimal(measure)), THRESHOLD);

        assertThat(respected).isEqualTo(expected);
    }
}
