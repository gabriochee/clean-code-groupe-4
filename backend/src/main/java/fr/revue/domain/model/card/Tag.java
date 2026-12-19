package fr.revue.domain.model.card;

import fr.revue.domain.exception.InvalidInputException;

public record Tag(String value) {

    public Tag {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException("Tag must not be blank");
        }
    }
}
