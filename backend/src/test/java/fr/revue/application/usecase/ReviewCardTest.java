package fr.revue.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import fr.revue.domain.exception.CardNotFoundException;
import fr.revue.domain.exception.CardNotReviewableException;
import fr.revue.domain.exception.InvalidInputException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.model.review.Conformity;
import fr.revue.domain.model.review.ReviewOutcome;
import fr.revue.domain.model.review.ReviewSession;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.domain.service.EvaluationPolicy;
import fr.revue.domain.service.LevelProgressionPolicy;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReviewCardTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final ReviewSessionRepository sessionRepository = new InMemoryReviewSessionRepository();
    private final ReviewCard reviewCard = new ReviewCard(
            cardRepository,
            sessionRepository,
            new EvaluationPolicy(),
            new LevelProgressionPolicy(),
            Clock.fixed(Instant.parse("2026-12-21T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void a_conform_review_promotes_the_card_and_records_the_review_date() {
        Card card = savedCardProposedToday(Level.LEVEL_1);

        ReviewOutcome outcome = reviewCard.execute(card.id(), new BigDecimal("9"), false);

        assertThat(outcome.previousLevel()).isEqualTo(Level.LEVEL_1);
        assertThat(outcome.card().level()).isEqualTo(Level.LEVEL_2);
        assertThat(outcome.card().lastReviewDate()).contains(TODAY);
        assertThat(outcome.waived()).isFalse();
        assertThat(cardRepository.findById(card.id()).orElseThrow().level()).isEqualTo(Level.LEVEL_2);
    }

    @Test
    void a_major_deviation_sends_the_card_back_to_level_1() {
        Card card = savedCardProposedToday(Level.LEVEL_4);

        ReviewOutcome outcome = reviewCard.execute(card.id(), new BigDecimal("50"), false);

        assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(outcome.card().level()).isEqualTo(Level.LEVEL_1);
    }

    @Test
    void a_waiver_promotes_the_card_while_keeping_the_measured_evaluation() {
        Card card = savedCardProposedToday(Level.LEVEL_1);

        ReviewOutcome outcome = reviewCard.execute(card.id(), new BigDecimal("50"), true);

        assertThat(outcome.evaluation().conformity()).isEqualTo(Conformity.MAJOR_DEVIATION);
        assertThat(outcome.card().level()).isEqualTo(Level.LEVEL_2);
        assertThat(outcome.waived()).isTrue();
    }

    @Test
    void a_conform_review_at_level_6_stabilizes_the_card() {
        Card card = savedCardProposedToday(Level.LEVEL_6);

        ReviewOutcome outcome = reviewCard.execute(card.id(), BigDecimal.ONE, false);

        assertThat(outcome.card().level()).isEqualTo(Level.STABILIZED);
    }

    @Test
    void marks_the_card_as_reviewed_in_todays_session() {
        Card card = savedCardProposedToday(Level.LEVEL_1);

        reviewCard.execute(card.id(), BigDecimal.ONE, false);

        ReviewSession session = sessionRepository.findByDate(TODAY).orElseThrow();
        assertThat(session.reviewedCardIds()).containsExactly(card.id());
    }

    @Test
    void refuses_to_review_the_same_card_twice() {
        Card card = savedCardProposedToday(Level.LEVEL_1);
        reviewCard.execute(card.id(), BigDecimal.ONE, false);

        assertThatThrownBy(() -> reviewCard.execute(card.id(), BigDecimal.ONE, false))
                .isInstanceOf(CardNotReviewableException.class);
    }

    @Test
    void refuses_a_card_that_was_not_proposed_today() {
        Card card = savedCard(Level.LEVEL_1);
        sessionRepository.createIfAbsent(ReviewSession.start(TODAY, Set.of()));

        assertThatThrownBy(() -> reviewCard.execute(card.id(), BigDecimal.ONE, false))
                .isInstanceOf(CardNotReviewableException.class);
    }

    @Test
    void refuses_a_review_when_no_session_was_started_today() {
        Card card = savedCard(Level.LEVEL_1);

        assertThatThrownBy(() -> reviewCard.execute(card.id(), BigDecimal.ONE, false))
                .isInstanceOf(CardNotReviewableException.class);
    }

    @Test
    void rejects_an_unknown_card() {
        assertThatThrownBy(() -> reviewCard.execute(UUID.randomUUID(), BigDecimal.ONE, false))
                .isInstanceOf(CardNotFoundException.class);
    }

    @Test
    void an_invalid_measure_changes_neither_the_card_nor_the_session() {
        Card card = savedCardProposedToday(Level.LEVEL_1);

        assertThatThrownBy(() -> reviewCard.execute(card.id(), new BigDecimal("-1"), false))
                .isInstanceOf(InvalidInputException.class);

        assertThat(cardRepository.findById(card.id()).orElseThrow().level()).isEqualTo(Level.LEVEL_1);
        assertThat(sessionRepository.findByDate(TODAY).orElseThrow().reviewedCardIds()).isEmpty();
    }

    private Card savedCardProposedToday(Level level) {
        Card card = savedCard(level);
        sessionRepository.createIfAbsent(ReviewSession.start(TODAY, Set.of(card.id())));
        return card;
    }

    private Card savedCard(Level level) {
        Card card = Card.create(
                new ModulePath("src/order/OrderService.ts"),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(BigDecimal.TEN),
                Set.of());
        Card cardAtLevel = level == Level.LEVEL_1 ? card : card.reviewed(level, TODAY.minusDays(1));
        cardRepository.save(cardAtLevel);
        return cardAtLevel;
    }
}
