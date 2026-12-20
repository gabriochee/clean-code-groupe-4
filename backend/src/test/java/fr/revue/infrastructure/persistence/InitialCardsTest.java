package fr.revue.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.card.Tag;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InitialCardsTest {

    private final List<Card> cards = InitialCards.all();

    @Test
    void provides_cards_with_distinct_ids() {
        assertThat(cards).isNotEmpty();
        assertThat(cards).extracting(Card::id).doesNotHaveDuplicates();
    }

    @Test
    void every_initial_card_starts_at_level_1() {
        assertThat(cards).extracting(Card::level).containsOnly(Level.LEVEL_1);
    }

    @Test
    void every_initial_card_is_tagged() {
        assertThat(cards).allSatisfy(card -> assertThat(card.tags()).isNotEmpty());
    }

    @Test
    void initial_cards_can_be_filtered_by_tag() {
        List<Card> frontCards = cards.stream()
                .filter(card -> card.hasAnyTagOf(Set.of(new Tag("front"))))
                .toList();

        assertThat(frontCards).hasSize(1);
    }
}
