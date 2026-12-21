package fr.revue.application.usecase;

import fr.revue.domain.exception.CardNotFoundException;
import fr.revue.domain.exception.CardNotReviewableException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.review.Conformity;
import fr.revue.domain.model.review.Evaluation;
import fr.revue.domain.model.review.ReviewOutcome;
import fr.revue.domain.model.review.ReviewSession;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.domain.service.EvaluationPolicy;
import fr.revue.domain.service.LevelProgressionPolicy;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;

public class ReviewCard {

    private final CardRepository cardRepository;
    private final ReviewSessionRepository reviewSessionRepository;
    private final EvaluationPolicy evaluationPolicy;
    private final LevelProgressionPolicy levelProgressionPolicy;
    private final Clock clock;

    public ReviewCard(
            CardRepository cardRepository,
            ReviewSessionRepository reviewSessionRepository,
            EvaluationPolicy evaluationPolicy,
            LevelProgressionPolicy levelProgressionPolicy,
            Clock clock) {
        this.cardRepository = cardRepository;
        this.reviewSessionRepository = reviewSessionRepository;
        this.evaluationPolicy = evaluationPolicy;
        this.levelProgressionPolicy = levelProgressionPolicy;
        this.clock = clock;
    }

    public ReviewOutcome execute(UUID cardId, BigDecimal measuredValue, boolean forceConformity) {
        LocalDate today = LocalDate.now(clock);
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new CardNotFoundException(cardId));
        ReviewSession reviewedSession = findTodaySession(today).markReviewed(cardId);

        Evaluation evaluation = evaluationPolicy.evaluate(card, measuredValue);
        Level newLevel = levelProgressionPolicy.nextLevel(card.level(), effectiveConformity(evaluation, forceConformity));
        Card reviewedCard = card.reviewed(newLevel, today);

        cardRepository.save(reviewedCard);
        reviewSessionRepository.save(reviewedSession);
        return new ReviewOutcome(reviewedCard, evaluation, card.level(), forceConformity);
    }

    private ReviewSession findTodaySession(LocalDate today) {
        return reviewSessionRepository.findByDate(today)
                .orElseThrow(() -> new CardNotReviewableException("No review session has been started today"));
    }

    private Conformity effectiveConformity(Evaluation evaluation, boolean forceConformity) {
        return forceConformity ? Conformity.CONFORM : evaluation.conformity();
    }
}
