package fr.revue.domain.model.card;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CardTest {

    private static final ModulePath MODULE = new ModulePath("src/order/OrderService.ts");
    private static final Threshold THRESHOLD = new Threshold(new BigDecimal("10"));
    private static final Tag BACK = new Tag("back");
    private static final Tag DOMAIN = new Tag("domain");
    private static final Tag FRONT = new Tag("front");

    @Test
    void a_created_card_keeps_what_the_user_entered() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of(BACK));

        assertThat(card.module()).isEqualTo(MODULE);
        assertThat(card.metric()).isEqualTo(Metric.CYCLOMATIC_COMPLEXITY);
        assertThat(card.threshold()).isEqualTo(THRESHOLD);
        assertThat(card.tags()).containsExactly(BACK);
    }

    @Test
    void a_created_card_starts_at_level_1_and_has_never_been_reviewed() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of());

        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        assertThat(card.lastReviewDate()).isEmpty();
    }

    @Test
    void each_created_card_has_its_own_identity() {
        Card first = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of());
        Card second = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of());

        assertThat(first.id()).isNotEqualTo(second.id());
        assertThat(first).isNotEqualTo(second);
    }

    @Test
    void a_card_is_equal_to_itself() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of());

        assertThat(card).isEqualTo(card).hasSameHashCodeAs(card);
    }

    @Test
    void tags_cannot_be_modified_from_outside() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of(BACK));

        assertThatThrownBy(() -> card.tags().add(FRONT))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void has_any_tag_of_when_at_least_one_searched_tag_matches() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of(BACK, DOMAIN));

        assertThat(card.hasAnyTagOf(Set.of(FRONT, DOMAIN))).isTrue();
    }

    @Test
    void has_no_tag_of_when_no_searched_tag_matches() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of(BACK));

        assertThat(card.hasAnyTagOf(Set.of(FRONT))).isFalse();
    }

    @Test
    void evaluating_a_measure_uses_the_card_metric_and_threshold() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of());
        Measure measure = new Measure(new BigDecimal("12"));

        Evaluation evaluation = card.evaluate(measure);

        assertThat(evaluation).isEqualTo(Evaluation.of(Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, measure));
    }

    @Test
    void evaluating_a_measure_does_not_change_the_card() {
        Card card = Card.create(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of());

        card.evaluate(new Measure(new BigDecimal("30")));

        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
        assertThat(card.lastReviewDate()).isEmpty();
    }

    @Test
    void rejects_a_card_without_metric() {
        assertThatThrownBy(() -> Card.create(MODULE, null, THRESHOLD, Set.of()))
                .isInstanceOf(NullPointerException.class);
    }
}
