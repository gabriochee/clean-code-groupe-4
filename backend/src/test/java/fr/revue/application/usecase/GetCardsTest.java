package fr.revue.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.port.CardRepository;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GetCardsTest {

    private static final Tag BACK = new Tag("back");
    private static final Tag DOMAIN = new Tag("domain");
    private static final Tag FRONT = new Tag("front");
    private static final Tag UNKNOWN = new Tag("unknown");

    private final Card backCard = aCardTagged(BACK, DOMAIN);
    private final Card frontCard = aCardTagged(FRONT);
    private final Card untaggedCard = aCardTagged();

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final GetCards getCards = new GetCards(cardRepository);

    @BeforeEach
    void save_cards() {
        cardRepository.save(backCard);
        cardRepository.save(frontCard);
        cardRepository.save(untaggedCard);
    }

    @Test
    void returns_all_cards_when_no_tag_is_searched() {
        assertThat(getCards.execute(Set.of()))
                .containsExactlyInAnyOrder(backCard, frontCard, untaggedCard);
    }

    @Test
    void returns_the_cards_having_the_searched_tag() {
        assertThat(getCards.execute(Set.of(BACK))).containsExactly(backCard);
    }

    @Test
    void returns_the_cards_having_at_least_one_of_the_searched_tags() {
        assertThat(getCards.execute(Set.of(DOMAIN, FRONT)))
                .containsExactlyInAnyOrder(backCard, frontCard);
    }

    @Test
    void returns_no_card_when_no_card_has_the_searched_tag() {
        assertThat(getCards.execute(Set.of(UNKNOWN))).isEmpty();
    }

    private static Card aCardTagged(Tag... tags) {
        return Card.create(
                new ModulePath("src/order/OrderService.ts"),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(new BigDecimal("10")),
                Set.of(tags));
    }
}
