package fr.revue.infrastructure.web.evaluation;

import fr.revue.application.usecase.EvaluateMeasure;
import fr.revue.application.usecase.ReviewCard;
import java.util.UUID;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cards/{cardId}")
public class CardReviewController {

    private final EvaluateMeasure evaluateMeasure;
    private final ReviewCard reviewCard;

    public CardReviewController(EvaluateMeasure evaluateMeasure, ReviewCard reviewCard) {
        this.evaluateMeasure = evaluateMeasure;
        this.reviewCard = reviewCard;
    }

    @PostMapping("/evaluation")
    public EvaluationResponse evaluate(@PathVariable UUID cardId, @RequestBody MeasureRequest request) {
        return EvaluationResponse.fromDomain(evaluateMeasure.execute(cardId, request.measuredValue()));
    }

    @PatchMapping("/review")
    public ReviewOutcomeResponse review(@PathVariable UUID cardId, @RequestBody ReviewRequest request) {
        return ReviewOutcomeResponse.fromDomain(
                reviewCard.execute(cardId, request.measuredValue(), request.isConformityForced()));
    }
}
