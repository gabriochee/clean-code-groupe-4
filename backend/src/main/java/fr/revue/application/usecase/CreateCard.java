package fr.revue.application.usecase;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.port.CardRepository;
import java.util.Set;

public final class CreateCard {

    private final CardRepository cardRepository;

    public CreateCard(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public Card execute(ModulePath module, Metric metric, Threshold threshold, Set<Tag> tags) {
        Card card = Card.create(module, metric, threshold, tags);
        cardRepository.save(card);
        return card;
    }
}
