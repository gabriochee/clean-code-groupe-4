package fr.revue.infrastructure.web.cards;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.revue.application.usecase.CreateCard;
import fr.revue.application.usecase.GetCards;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Metric;
import fr.revue.domain.model.card.ModulePath;
import fr.revue.domain.model.card.Tag;
import fr.revue.domain.model.card.Threshold;
import fr.revue.domain.port.CardRepository;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.web.error.ApiExceptionHandler;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CardControllerTest {

    private final CardRepository cardRepository = new InMemoryCardRepository();
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new CardController(new CreateCard(cardRepository), new GetCards(cardRepository)))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @BeforeEach
    void save_cards() {
        cardRepository.save(aCard("src/order/OrderService.ts", "back", "domain"));
        cardRepository.save(aCard("src/components/Cart.tsx", "front"));
    }

    @Test
    void returns_all_cards_when_no_tag_is_given() throws Exception {
        mockMvc.perform(get("/cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void returns_the_cards_having_one_of_the_given_tags() throws Exception {
        mockMvc.perform(get("/cards").param("tags", "domain", "unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].module").value("src/order/OrderService.ts"))
                .andExpect(jsonPath("$[0].tags", containsInAnyOrder("back", "domain")));
    }

    @Test
    void creates_a_card_at_level_1() throws Exception {
        postCard("""
                {"module": "src/order/OrderService.ts", "metric": "TEST_COVERAGE",
                 "threshold": 80, "tags": ["back"]}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.module").value("src/order/OrderService.ts"))
                .andExpect(jsonPath("$.metric").value("TEST_COVERAGE"))
                .andExpect(jsonPath("$.threshold").value(80))
                .andExpect(jsonPath("$.tags[0]").value("back"))
                .andExpect(jsonPath("$.level").value("LEVEL_1"))
                .andExpect(jsonPath("$.lastReviewDate").doesNotExist());
    }

    @Test
    void a_created_card_can_be_found_afterwards() throws Exception {
        postCard("""
                {"module": "src/payment/PaymentService.ts", "metric": "FUNCTION_LENGTH", "threshold": 30}
                """);

        mockMvc.perform(get("/cards"))
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"module\": \"\", \"metric\": \"TEST_COVERAGE\", \"threshold\": 80}",
        "{\"module\": \"src/A.ts\", \"metric\": \"UNKNOWN\", \"threshold\": 80}",
        "{\"module\": \"src/A.ts\", \"threshold\": 80}",
        "{\"module\": \"src/A.ts\", \"metric\": \"TEST_COVERAGE\", \"threshold\": 0}",
        "{\"module\": \"src/A.ts\", \"metric\": \"TEST_COVERAGE\"}",
        "{\"module\": \"src/A.ts\", \"metric\": \"TEST_COVERAGE\", \"threshold\": 80, \"tags\": [\" \"]}"
    })
    void rejects_invalid_card_data_with_a_400_and_a_message(String invalidBody) throws Exception {
        postCard(invalidBody)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    private ResultActions postCard(String body) throws Exception {
        return mockMvc.perform(post("/cards").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static Card aCard(String module, String... tags) {
        return Card.create(
                new ModulePath(module),
                Metric.CYCLOMATIC_COMPLEXITY,
                new Threshold(new BigDecimal("10")),
                Arrays.stream(tags).map(Tag::new).collect(Collectors.toSet()));
    }
}
