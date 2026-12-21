package fr.revue.infrastructure.web.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.revue.domain.exception.CardNotFoundException;
import fr.revue.domain.exception.CardNotReviewableException;
import fr.revue.domain.exception.InvalidInputException;
import fr.revue.domain.exception.ReviewSessionAlreadyExistsException;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class ApiExceptionHandlerTest {

    private static final UUID UNKNOWN_CARD_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new FailingController())
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    @Test
    void translates_an_invalid_input_into_a_400_with_its_message() throws Exception {
        mockMvc.perform(get("/invalid-input"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Threshold must be strictly positive"));
    }

    @Test
    void translates_a_card_that_cannot_be_reviewed_into_a_400() throws Exception {
        mockMvc.perform(get("/not-reviewable"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Card is not pending in this review session"));
    }

    @Test
    void translates_an_unknown_card_into_a_404_with_its_message() throws Exception {
        mockMvc.perform(get("/unknown-card"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No card found with id: " + UNKNOWN_CARD_ID));
    }

    @Test
    void translates_an_existing_review_session_into_a_409_with_its_message() throws Exception {
        mockMvc.perform(get("/existing-session"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A review session already exists for date: 2026-12-21"));
    }

    @Test
    void translates_a_malformed_body_into_a_400_with_a_message() throws Exception {
        mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @RestController
    static class FailingController {

        @GetMapping("/invalid-input")
        void invalidInput() {
            throw new InvalidInputException("Threshold must be strictly positive");
        }

        @GetMapping("/not-reviewable")
        void notReviewable() {
            throw new CardNotReviewableException("Card is not pending in this review session");
        }

        @GetMapping("/unknown-card")
        void unknownCard() {
            throw new CardNotFoundException(UNKNOWN_CARD_ID);
        }

        @GetMapping("/existing-session")
        void existingSession() {
            throw new ReviewSessionAlreadyExistsException(LocalDate.of(2026, 12, 21));
        }

        @PostMapping("/body")
        void body(@RequestBody Payload payload) {
        }

        record Payload(String value) {
        }
    }
}
