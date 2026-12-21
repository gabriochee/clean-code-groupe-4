package fr.revue.domain.exception;

import java.util.UUID;

public class CardNotFoundException extends RuntimeException {

    public CardNotFoundException(UUID cardId) {
        super("No card found with id: " + cardId);
    }
}
