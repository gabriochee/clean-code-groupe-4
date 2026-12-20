package fr.revue.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Threshold;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InMemoryCardRepositoryTest {

    private final InMemoryCardRepository repository = new InMemoryCardRepository();

    @Test
    void finds_a_saved_card_by_its_id() {
        Card card = aCard("src/order/OrderService.ts");

        repository.save(card);

        assertThat(repository.findById(card.id())).contains(card);
    }

    @Test
    void finds_nothing_for_an_unknown_id() {
        assertThat(repository.findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void finds_all_saved_cards() {
        Card first = aCard("src/order/OrderService.ts");
        Card second = aCard("src/payment/PaymentService.ts");

        repository.save(first);
        repository.save(second);

        assertThat(repository.findAll()).containsExactlyInAnyOrder(first, second);
    }

    @Test
    void saving_the_same_card_twice_keeps_a_single_card() {
        Card card = aCard("src/order/OrderService.ts");

        repository.save(card);
        repository.save(card);

        assertThat(repository.findAll()).containsExactly(card);
    }

    @Test
    void is_empty_when_nothing_was_saved() {
        assertThat(repository.findAll()).isEmpty();
    }

    private static Card aCard(String module) {
        return Card.create(
                new ModulePath(module),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(new BigDecimal("10")),
                Set.of());
    }
}
