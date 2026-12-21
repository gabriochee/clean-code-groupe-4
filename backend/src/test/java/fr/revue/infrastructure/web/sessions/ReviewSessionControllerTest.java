package fr.revue.infrastructure.web.sessions;

import fr.revue.application.usecase.StartReviewSession;
import fr.revue.domain.service.ReviewSchedulePolicy;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;
import fr.revue.infrastructure.web.error.ApiExceptionHandler;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReviewSessionControllerTest {

  private final Clock clock = Clock.fixed(
      Instant.parse("2026-12-21T12:00:00Z"),
      ZoneOffset.UTC);

  private final StartReviewSession useCase = new StartReviewSession(
      new InMemoryCardRepository(),
      new InMemoryReviewSessionRepository(),
      new ReviewSchedulePolicy(LocalDate.of(2026, 12, 21)),
      clock);

  private final MockMvc mockMvc = MockMvcBuilders
      .standaloneSetup(new ReviewSessionController(useCase))
      .setControllerAdvice(new ApiExceptionHandler())
      .build();

  @Test
  void shouldStartSessionForToday() throws Exception {
    mockMvc.perform(post("/review-sessions"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.date").value("2026-12-21"))
        .andExpect(jsonPath("$.cards").isEmpty());
  }

  @Test
  void shouldStartSessionForRequestedDate() throws Exception {
    mockMvc.perform(post("/review-sessions")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"date": "2026-12-22"}
            """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.date").value("2026-12-22"));
  }

  @Test
  void shouldRejectDuplicateSession() throws Exception {
    mockMvc.perform(post("/review-sessions"))
        .andExpect(status().isCreated());

    mockMvc.perform(post("/review-sessions"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").isNotEmpty());
  }
}
