package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.revue.domain.exception.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ModulePathTest {

    @Test
    void keeps_the_path_of_the_module() {
        ModulePath modulePath = new ModulePath("src/order/OrderService.ts");

        assertThat(modulePath.value()).isEqualTo("src/order/OrderService.ts");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejects_a_blank_path(String blankPath) {
        assertThatThrownBy(() -> new ModulePath(blankPath))
                .isInstanceOf(InvalidInputException.class);
    }
}
