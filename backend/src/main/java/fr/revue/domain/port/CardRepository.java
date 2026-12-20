package fr.revue.domain.port;

import fr.revue.domain.model.card.Card;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardRepository {

    void save(Card card);

    Optional<Card> findById(UUID id);

    List<Card> findAll();
}
