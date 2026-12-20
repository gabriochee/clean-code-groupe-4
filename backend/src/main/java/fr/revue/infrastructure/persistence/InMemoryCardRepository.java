package fr.revue.infrastructure.persistence;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.port.CardRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryCardRepository implements CardRepository {

    private final Map<UUID, Card> cards = new ConcurrentHashMap<>();

    @Override
    public void save(Card card) {
        cards.put(card.id(), card);
    }

    @Override
    public Optional<Card> findById(UUID id) {
        return Optional.ofNullable(cards.get(id));
    }

    @Override
    public List<Card> findAll() {
        return List.copyOf(cards.values());
    }
}
