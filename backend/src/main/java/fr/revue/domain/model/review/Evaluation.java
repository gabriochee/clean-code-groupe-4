package fr.revue.domain.model.review;

import fr.revue.domain.model.card.Comparison;
import java.math.BigDecimal;

public record Evaluation(
        BigDecimal measuredValue,
        BigDecimal threshold,
        Comparison comparison,
        BigDecimal deviationRate,
        Conformity conformity) {
}
