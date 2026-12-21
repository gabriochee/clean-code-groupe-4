package fr.revue.infrastructure.web.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.revue.application.usecase.EvaluateMeasure;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.service.EvaluationPolicy;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.web.error.ApiExceptionHandler;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CardReviewControllerTest {

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new CardReviewController(new EvaluateMeasure(cardRepository, new EvaluationPolicy())))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
    private Card card;

    @BeforeEach
    void saveCard() {
        card = Card.create(
                new ModulePath("src/order/OrderService.ts"),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(BigDecimal.TEN),
                Set.of());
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

    private ResultActions evaluate(UUID cardId, String body) throws Exception {
        return mockMvc.perform(post("/cards/{cardId}/evaluation", cardId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
