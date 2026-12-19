package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.revue.domain.exception.InvalidInputException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ThresholdTest {

    @Test
    void keeps_a_strictly_positive_value() {
        Threshold threshold = new Threshold(new BigDecimal("0.01"));

        assertThat(threshold.value()).isEqualByComparingTo("0.01");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0.01", "-10"})
    void rejects_a_value_that_is_not_strictly_positive(String value) {
        BigDecimal invalidValue = new BigDecimal(value);

        assertThatThrownBy(() -> new Threshold(invalidValue))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void rejects_a_missing_value() {
        assertThatThrownBy(() -> new Threshold(null))
                .isInstanceOf(InvalidInputException.class);
    }
}