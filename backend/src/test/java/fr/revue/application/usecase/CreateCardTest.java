package fr.revue.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.port.CardRepository;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CreateCardTest {

    private static final ModulePath MODULE = new ModulePath("src/order/OrderService.ts");
    private static final Threshold THRESHOLD = new Threshold(new BigDecimal("10"));
    private static final Tag BACK = new Tag("back");

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final CreateCard createCard = new CreateCard(cardRepository);

    @Test
    void creates_a_card_at_level_1_with_the_given_information() {
        Card card = createCard.execute(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of(BACK));

        assertThat(card.module()).isEqualTo(MODULE);
        assertThat(card.metric()).isEqualTo(Metric.CYCLOMATIC_COMPLEXITY);
        assertThat(card.threshold()).isEqualTo(THRESHOLD);
        assertThat(card.tags()).containsExactly(BACK);
        assertThat(card.level()).isEqualTo(Level.LEVEL_1);
    }

    @Test
    void saves_the_created_card() {
        Card card = createCard.execute(MODULE, Metric.CYCLOMATIC_COMPLEXITY, THRESHOLD, Set.of());

        assertThat(cardRepository.findAll()).containsExactly(card);
    }
}
