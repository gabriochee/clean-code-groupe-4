package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ConformityTest {

    @ParameterizedTest
    @CsvSource({
            "0, CONFORM",
            "0.05, MINOR_DEVIATION",
            "0.2, MINOR_DEVIATION",
            "0.21, MAJOR_DEVIATION"
    })
    void depends_on_the_deviation(String rate, Conformity expected) {
        Deviation deviation = new Deviation(new BigDecimal(rate));

        assertThat(Conformity.of(deviation)).isEqualTo(expected);
    }
}
