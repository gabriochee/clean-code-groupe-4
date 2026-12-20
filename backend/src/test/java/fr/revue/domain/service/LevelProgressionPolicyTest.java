package fr.revue.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.review.Conformity;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class LevelProgressionPolicyTest {

    private final LevelProgressionPolicy policy = new LevelProgressionPolicy();

    @ParameterizedTest
    @CsvSource({
            "LEVEL_1, LEVEL_2",
            "LEVEL_5, LEVEL_6",
            "LEVEL_6, STABILIZED"
    })
    void a_conform_review_promotes_the_card(Level current, Level expected) {
        assertThat(policy.nextLevel(current, Conformity.CONFORM)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            "LEVEL_1, LEVEL_1",
            "LEVEL_2, LEVEL_1",
            "LEVEL_6, LEVEL_5"
    })
    void a_minor_deviation_demotes_the_card_without_going_below_level_1(Level current, Level expected) {
        assertThat(policy.nextLevel(current, Conformity.MINOR_DEVIATION)).isEqualTo(expected);
    }

    @ParameterizedTest
    @EnumSource(value = Level.class, names = "STABILIZED", mode = EnumSource.Mode.EXCLUDE)
    void a_major_deviation_sends_the_card_back_to_level_1(Level current) {
        assertThat(policy.nextLevel(current, Conformity.MAJOR_DEVIATION)).isEqualTo(Level.LEVEL_1);
    }

    @ParameterizedTest
    @EnumSource(Conformity.class)
    void a_stabilized_card_never_leaves_its_level(Conformity conformity) {
        assertThat(policy.nextLevel(Level.STABILIZED, conformity)).isEqualTo(Level.STABILIZED);
    }
}
