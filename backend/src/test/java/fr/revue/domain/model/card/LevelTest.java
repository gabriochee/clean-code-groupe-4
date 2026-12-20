package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class LevelTest {

    @Test
    void a_new_card_starts_at_level_1() {
        assertThat(Level.initial()).isEqualTo(Level.LEVEL_1);
    }

    @ParameterizedTest
    @CsvSource({
            "LEVEL_1, LEVEL_2",
            "LEVEL_2, LEVEL_3",
            "LEVEL_3, LEVEL_4",
            "LEVEL_4, LEVEL_5",
            "LEVEL_5, LEVEL_6",
            "LEVEL_6, STABILIZED",
            "STABILIZED, STABILIZED"
    })
    void promote_moves_to_the_next_level(Level current, Level expected) {
        assertThat(current.promote()).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "LEVEL_1, LEVEL_1",
            "LEVEL_2, LEVEL_1",
            "LEVEL_3, LEVEL_2",
            "LEVEL_4, LEVEL_3",
            "LEVEL_5, LEVEL_4",
            "LEVEL_6, LEVEL_5",
            "STABILIZED, STABILIZED"
    })
    void demote_moves_back_one_level_without_going_below_level_1(Level current, Level expected) {
        assertThat(current.demote()).isEqualTo(expected);
    }

    @Test
    void only_the_stabilized_level_is_stabilized() {
        assertThat(Level.STABILIZED.isStabilized()).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = Level.class, names = "STABILIZED", mode = EnumSource.Mode.EXCLUDE)
    void review_levels_are_not_stabilized(Level level) {
        assertThat(level.isStabilized()).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
            "LEVEL_1, 1",
            "LEVEL_2, 2",
            "LEVEL_3, 3",
            "LEVEL_4, 5",
            "LEVEL_5, 8",
            "LEVEL_6, 13"
    })
    void review_interval_follows_the_fibonacci_sequence(Level level, int expectedDays) {
        assertThat(level.reviewIntervalInDays()).isEqualTo(expectedDays);
    }

    @Test
    void a_stabilized_level_has_no_review_interval() {
        assertThatThrownBy(Level.STABILIZED::reviewIntervalInDays)
                .isInstanceOf(IllegalStateException.class);
    }
}
