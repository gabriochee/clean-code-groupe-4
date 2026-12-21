package fr.revue.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.revue.domain.exception.CardNotFoundException;
import fr.revue.domain.exception.InvalidInputException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.model.review.Conformity;
import fr.revue.domain.model.review.Evaluation;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.service.EvaluationPolicy;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EvaluateMeasureTest {

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final EvaluateMeasure evaluateMeasure = new EvaluateMeasure(cardRepository, new EvaluationPolicy());

    @Test
    void evaluates_the_measure_against_the_threshold_of_the_card() {
        Card card = savedCard();

        Evaluation evaluation = evaluateMeasure.execute(card.id(), new BigDecimal("12"));

        assertThat(evaluation.conformity()).isEqualTo(Conformity.MINOR_DEVIATION);
        assertThat(evaluation.deviationRate()).isEqualByComparingTo("0.2");
    }

    @Test
    void leaves_the_card_unchanged() {
        Card card = savedCard();

        evaluateMeasure.execute(card.id(), new BigDecimal("50"));

        Card storedCard = cardRepository.findById(card.id()).orElseThrow();
        assertThat(storedCard.level()).isEqualTo(Level.LEVEL_1);
        assertThat(storedCard.lastReviewDate()).isEmpty();
    }

    @Test
    void rejects_an_unknown_card() {
        assertThatThrownBy(() -> evaluateMeasure.execute(UUID.randomUUID(), BigDecimal.ONE))
                .isInstanceOf(CardNotFoundException.class);
    }

    @Test
    void rejects_a_negative_measure() {
        Card card = savedCard();

        assertThatThrownBy(() -> evaluateMeasure.execute(card.id(), new BigDecimal("-1")))
                .isInstanceOf(InvalidInputException.class);
    }

    private Card savedCard() {
        Card card = Card.create(
                new ModulePath("src/order/OrderService.ts"),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(BigDecimal.TEN),
                Set.of());
        cardRepository.save(card);
        return card;
    }
}
