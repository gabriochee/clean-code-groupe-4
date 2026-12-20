package fr.revue.domain.model.review;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;

public record ReviewOutcome(
        Card card,
        Evaluation evaluation,
        Level previousLevel,
        boolean waived) {
}
