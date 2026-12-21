package fr.revue.infrastructure.web.evaluation;

import fr.revue.application.usecase.EvaluateMeasure;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cards/{cardId}")
public class CardReviewController {

    private final EvaluateMeasure evaluateMeasure;

    public CardReviewController(EvaluateMeasure evaluateMeasure) {
        this.evaluateMeasure = evaluateMeasure;
    }

    @PostMapping("/evaluation")
    public EvaluationResponse evaluate(@PathVariable UUID cardId, @RequestBody MeasureRequest request) {
        return EvaluationResponse.fromDomain(evaluateMeasure.execute(cardId, request.measuredValue()));
    }
}
