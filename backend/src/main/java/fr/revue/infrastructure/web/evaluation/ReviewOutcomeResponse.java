package fr.revue.infrastructure.web.evaluation;

import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.review.ReviewOutcome;
import fr.revue.infrastructure.web.cards.CardResponse;

public record ReviewOutcomeResponse(
        CardResponse card,
        EvaluationResponse evaluation,
        Level previousLevel,
        boolean waived) {

    public static ReviewOutcomeResponse fromDomain(ReviewOutcome outcome) {
        return new ReviewOutcomeResponse(
                CardResponse.fromDomain(outcome.card()),
                EvaluationResponse.fromDomain(outcome.evaluation()),
                outcome.previousLevel(),
                outcome.waived());
    }
}
