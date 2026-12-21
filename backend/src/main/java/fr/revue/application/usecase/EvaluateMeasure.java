package fr.revue.application.usecase;

import fr.revue.domain.exception.CardNotFoundException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.review.Evaluation;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.service.EvaluationPolicy;
import java.math.BigDecimal;
import java.util.UUID;

public class EvaluateMeasure {

    private final CardRepository cardRepository;
    private final EvaluationPolicy evaluationPolicy;

    public EvaluateMeasure(CardRepository cardRepository, EvaluationPolicy evaluationPolicy) {
        this.cardRepository = cardRepository;
        this.evaluationPolicy = evaluationPolicy;
    }

    public Evaluation execute(UUID cardId, BigDecimal measuredValue) {
        Card card = cardRepository.findById(cardId).orElseThrow(() -> new CardNotFoundException(cardId));
        return evaluationPolicy.evaluate(card, measuredValue);
    }
}
