package fr.revue.infrastructure.web.cards;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CardResponseTest {

    @Test
    void exposes_the_card_as_described_in_the_swagger() {
        Card card = Card.create(
                new ModulePath("src/order/OrderService.ts"),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(new BigDecimal("10")),
                Set.of(new Tag("domain"), new Tag("back")));

        CardResponse response = CardResponse.fromDomain(card);

        assertThat(response.id()).isEqualTo(card.id());
        assertThat(response.module()).isEqualTo("src/order/OrderService.ts");
        assertThat(response.metric()).isEqualTo(Metric.CYCLOMATIC_COMPLEXITY);
        assertThat(response.threshold()).isEqualByComparingTo("10");
        assertThat(response.tags()).containsExactly("back", "domain");
        assertThat(response.level()).isEqualTo(Level.LEVEL_1);
        assertThat(response.lastReviewDate()).isNull();
    }
}
