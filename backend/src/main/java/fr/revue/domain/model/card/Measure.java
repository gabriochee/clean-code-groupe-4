package fr.revue.domain.model.card;

import fr.revue.domain.exception.InvalidInputException;
import java.math.BigDecimal;

public record Measure(BigDecimal value) {

    public Measure {
        if (value == null || value.signum() < 0) {
            throw new InvalidInputException("Measure must be positive or zero");
        }
    }
}
