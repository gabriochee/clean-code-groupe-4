package fr.revue.domain.model.card;

import fr.revue.domain.exception.InvalidInputException;

public record ModulePath(String value) {

    public ModulePath {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException("Module path must not be blank");
        }
    }
}
