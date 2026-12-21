package fr.revue.infrastructure.web.cards;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.Tag;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record CardResponse(
        UUID id,
        String module,
        Metric metric,
        BigDecimal threshold,
        List<String> tags,
        Level level,
        LocalDate lastReviewDate) {

    public static CardResponse fromDomain(Card card) {
        return new CardResponse(
                card.id(),
                card.module().value(),
                card.metric(),
                card.threshold().value(),
                sortedTagValues(card),
                card.level(),
                card.lastReviewDate().orElse(null));
    }

    private static List<String> sortedTagValues(Card card) {
        return card.tags().stream()
                .map(Tag::value)
                .sorted()
                .toList();
    }
}
