package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.revue.domain.exception.InvalidInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TagTest {

    @Test
    void is_equal_to_another_tag_with_the_same_value() {
        assertThat(new Tag("back")).isEqualTo(new Tag("back"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejects_a_blank_value(String blankValue) {
        assertThatThrownBy(() -> new Tag(blankValue))
                .isInstanceOf(InvalidInputException.class);
    }
}
