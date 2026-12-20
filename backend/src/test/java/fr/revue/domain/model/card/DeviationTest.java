package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeviationTest {

    @ParameterizedTest
    @CsvSource({
            "12, 10, 0.2",
            "8, 10, 0.2",
            "13, 10, 0.3",
            "70, 80, 0.125"
    })
    void is_the_gap_between_measure_and_threshold_relative_to_the_threshold(
            String measure, String threshold, String expectedRate) {
        Deviation deviation = Deviation.between(
                new Measure(new BigDecimal(measure)),
                new Threshold(new BigDecimal(threshold)));

        assertThat(deviation.rate()).isEqualByComparingTo(expectedRate);
    }

    @Test
    void none_has_a_zero_rate() {
        assertThat(Deviation.none().rate()).isEqualByComparingTo("0");
        assertThat(Deviation.none().isNone()).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"0.1, true", "0.2, true", "0.2001, false", "0.3, false"})
    void is_within_tolerance_up_to_twenty_percent(String rate, boolean expected) {
        Deviation deviation = new Deviation(new BigDecimal(rate));

        assertThat(deviation.isWithinTolerance()).isEqualTo(expected);
    }

    @Test
    void rejects_a_negative_rate() {
        BigDecimal negativeRate = new BigDecimal("-0.1");

        assertThatThrownBy(() -> new Deviation(negativeRate))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
