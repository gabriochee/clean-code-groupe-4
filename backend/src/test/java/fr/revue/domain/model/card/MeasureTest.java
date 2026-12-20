package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.revue.domain.exception.InvalidInputException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MeasureTest {

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.5", "12"})
    void keeps_a_value_positive_or_zero(String value) {
        Measure measure = new Measure(new BigDecimal(value));

        assertThat(measure.value()).isEqualByComparingTo(value);
    }

    @Test
    void rejects_a_negative_value() {
        BigDecimal negativeValue = new BigDecimal("-0.01");

        assertThatThrownBy(() -> new Measure(negativeValue))
                .isInstanceOf(InvalidInputException.class);
    }

    @Test
    void rejects_a_missing_value() {
        assertThatThrownBy(() -> new Measure(null))
                .isInstanceOf(InvalidInputException.class);
    }
}
