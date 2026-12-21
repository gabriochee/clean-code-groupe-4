package fr.revue.infrastructure.web.evaluation;

import fr.revue.domain.model.card.Comparison;
import fr.revue.domain.model.review.Conformity;
import fr.revue.domain.model.review.Evaluation;
import java.math.BigDecimal;

public record EvaluationResponse(
        BigDecimal measuredValue,
        BigDecimal threshold,
        Comparison comparison,
        BigDecimal deviationRate,
        Conformity conformity) {

    public static EvaluationResponse fromDomain(Evaluation evaluation) {
        return new EvaluationResponse(
                evaluation.measuredValue(),
                evaluation.threshold(),
                evaluation.comparison(),
                evaluation.deviationRate(),
                evaluation.conformity());
    }
}
