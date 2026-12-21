package fr.revue.infrastructure.web.cards;

import fr.revue.application.usecase.CreateCard;
import fr.revue.application.usecase.GetCards;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Tag;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cards")
public class CardController {

    private final CreateCard createCard;
    private final GetCards getCards;

    public CardController(CreateCard createCard, GetCards getCards) {
        this.createCard = createCard;
        this.getCards = getCards;
    }

    @GetMapping
    public List<CardResponse> getCards(@RequestParam(required = false) List<String> tags) {
        return getCards.execute(toTags(tags)).stream()
                .map(CardResponse::fromDomain)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CardResponse createCard(@RequestBody CreateCardRequest request) {
        Card card = createCard.execute(
                request.modulePath(),
                request.requiredMetric(),
                request.requiredThreshold(),
                request.cardTags());
        return CardResponse.fromDomain(card);
    }

    private static Set<Tag> toTags(List<String> tags) {
        if (tags == null) {
            return Set.of();
        }
        return tags.stream()
                .map(Tag::new)
                .collect(Collectors.toUnmodifiableSet());
    }
}
