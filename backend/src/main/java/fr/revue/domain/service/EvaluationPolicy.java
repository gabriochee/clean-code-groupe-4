package fr.revue.domain.service;

import fr.revue.domain.exception.InvalidInputException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.model.review.Conformity;
import fr.revue.domain.model.review.Evaluation;
import java.math.BigDecimal;
import java.math.MathContext;

public class EvaluationPolicy {

    private static final BigDecimal MINOR_DEVIATION_LIMIT = new BigDecimal("0.2");

    public Evaluation evaluate(Card card, BigDecimal measuredValue) {
        requireNonNegative(measuredValue);
        Threshold threshold = card.threshold();

        if (card.metric().isRespected(measuredValue, threshold)) {
            return buildEvaluation(card, measuredValue, BigDecimal.ZERO, Conformity.CONFORM);
        }

        BigDecimal gap = measuredValue.subtract(threshold.value()).abs();
        return buildEvaluation(card, measuredValue, relativeGap(gap, threshold), classifyDeviation(gap, threshold));
    }

    private void requireNonNegative(BigDecimal measuredValue) {
        if (measuredValue == null || measuredValue.signum() < 0) {
            throw new InvalidInputException("Measured value must not be negative");
        }
    }

    private BigDecimal relativeGap(BigDecimal gap, Threshold threshold) {
        return gap.divide(threshold.value(), MathContext.DECIMAL128);
    }

    // Compared without division so the 20 % boundary is never affected by rounding.
    private Conformity classifyDeviation(BigDecimal gap, Threshold threshold) {
        BigDecimal minorDeviationGap = threshold.value().multiply(MINOR_DEVIATION_LIMIT);
        return gap.compareTo(minorDeviationGap) <= 0 ? Conformity.MINOR_DEVIATION : Conformity.MAJOR_DEVIATION;
    }

    private Evaluation buildEvaluation(Card card, BigDecimal measuredValue, BigDecimal deviationRate, Conformity conformity) {
        return new Evaluation(
                measuredValue,
                card.threshold().value(),
                card.metric().comparison(),
                deviationRate,
                conformity);
    }
}
