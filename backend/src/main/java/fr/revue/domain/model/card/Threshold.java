package fr.revue.domain.model.card;

import fr.revue.domain.exception.InvalidInputException;
import java.math.BigDecimal;

public record Threshold(BigDecimal value) {

    public Threshold {
        if (value == null || value.signum() <= 0) {
            throw new InvalidInputException("Threshold must be strictly positive");
        }
    }
}