package fr.revue.application.usecase;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.port.CardRepository;
import java.util.List;
import java.util.Set;

public final class GetCards {

    private final CardRepository cardRepository;

    public GetCards(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public List<Card> execute(Set<Tag> searchedTags) {
        List<Card> cards = cardRepository.findAll();
        if (searchedTags.isEmpty()) {
            return cards;
        }
        return cards.stream()
                .filter(card -> card.hasAnyTagOf(searchedTags))
                .toList();
    }
}
