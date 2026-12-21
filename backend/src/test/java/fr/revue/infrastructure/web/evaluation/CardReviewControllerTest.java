package fr.revue.infrastructure.web.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.revue.application.usecase.EvaluateMeasure;
import fr.revue.application.usecase.ReviewCard;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.model.review.ReviewSession;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.domain.service.EvaluationPolicy;
import fr.revue.domain.service.LevelProgressionPolicy;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;
import fr.revue.infrastructure.web.error.ApiExceptionHandler;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CardReviewControllerTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 21);

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final ReviewSessionRepository sessionRepository = new InMemoryReviewSessionRepository();
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new CardReviewController(
                    new EvaluateMeasure(cardRepository, new EvaluationPolicy()),
                    new ReviewCard(
                            cardRepository,
                            sessionRepository,
                            new EvaluationPolicy(),
                            new LevelProgressionPolicy(),
                            Clock.fixed(Instant.parse("2026-12-21T10:00:00Z"), ZoneOffset.UTC))))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
    private Card card;

    @BeforeEach
    void saveCard() {
        card = Card.create(
                new ModulePath("src/order/OrderService.ts"),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(BigDecimal.TEN),
                Set.of(new Tag("back")));
        cardRepository.save(card);
    }

    @Test
    void evaluates_a_measure_with_the_fields_of_the_swagger_evaluation_schema() throws Exception {
        evaluate(card.id(), "{\"measuredValue\": 12}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measuredValue").value(12))
                .andExpect(jsonPath("$.threshold").value(10))
                .andExpect(jsonPath("$.comparison").value("AT_MOST"))
                .andExpect(jsonPath("$.deviationRate").value(0.2))
                .andExpect(jsonPath("$.conformity").value("MINOR_DEVIATION"));
    }

    @Test
    void a_conform_measure_has_no_deviation() throws Exception {
        evaluate(card.id(), "{\"measuredValue\": 8}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deviationRate").value(0))
                .andExpect(jsonPath("$.conformity").value("CONFORM"));
    }

    @Test
    void rejects_a_negative_measure_with_a_message() throws Exception {
        evaluate(card.id(), "{\"measuredValue\": -1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void rejects_a_request_without_measure_with_a_message() throws Exception {
        evaluate(card.id(), "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void rejects_an_unreadable_body_with_a_message() throws Exception {
        evaluate(card.id(), "not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void answers_not_found_for_an_unknown_card() throws Exception {
        evaluate(UUID.randomUUID(), "{\"measuredValue\": 5}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void does_not_change_the_card() throws Exception {
        evaluate(card.id(), "{\"measuredValue\": 50}");

        assertThat(cardRepository.findById(card.id()).orElseThrow().lastReviewDate()).isEmpty();
    }

    @Test
    void reviews_a_proposed_card_with_the_fields_of_the_swagger_review_outcome() throws Exception {
        proposeToday(card);

        review(card.id(), "{\"measuredValue\": 9}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.card.id").value(card.id().toString()))
                .andExpect(jsonPath("$.card.level").value("LEVEL_2"))
                .andExpect(jsonPath("$.card.lastReviewDate").value("2026-12-21"))
                .andExpect(jsonPath("$.card.tags[0]").value("back"))
                .andExpect(jsonPath("$.evaluation.conformity").value("CONFORM"))
                .andExpect(jsonPath("$.previousLevel").value("LEVEL_1"))
                .andExpect(jsonPath("$.waived").value(false));
    }

    @Test
    void a_waiver_keeps_the_measured_evaluation_and_promotes_the_card() throws Exception {
        proposeToday(card);

        review(card.id(), "{\"measuredValue\": 50, \"forceConformity\": true}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.evaluation.conformity").value("MAJOR_DEVIATION"))
                .andExpect(jsonPath("$.card.level").value("LEVEL_2"))
                .andExpect(jsonPath("$.waived").value(true));
    }

    @Test
    void refuses_to_review_a_card_not_proposed_today_with_a_message() throws Exception {
        review(card.id(), "{\"measuredValue\": 9}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void refuses_a_negative_measure_during_a_review() throws Exception {
        proposeToday(card);

        review(card.id(), "{\"measuredValue\": -1}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void answers_not_found_when_reviewing_an_unknown_card() throws Exception {
        review(UUID.randomUUID(), "{\"measuredValue\": 9}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private void proposeToday(Card proposedCard) {
        sessionRepository.createIfAbsent(ReviewSession.start(TODAY, Set.of(proposedCard.id())));
    }

    private ResultActions review(UUID cardId, String body) throws Exception {
        return mockMvc.perform(patch("/cards/{cardId}/review", cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions evaluate(UUID cardId, String body) throws Exception {
        return mockMvc.perform(post("/cards/{cardId}/evaluation", cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
