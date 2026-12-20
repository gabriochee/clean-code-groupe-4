package fr.revue.infrastructure.config;

import fr.revue.application.usecase.StartReviewSession;
import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReviewSessionConfigurationTest {

  @Test
  void shouldProvideInMemoryReviewSessionRepository() {
    try (var context = createContext()) {
      var repository = context.getBean(
          ReviewSessionRepository.class);

      assertInstanceOf(
          InMemoryReviewSessionRepository.class,
          repository);
    }
  }

  @Test
  void shouldProvideConfiguredStartReviewSession() {
    try (var context = createContext()) {
      var useCase = context.getBean(StartReviewSession.class);
      var repository = context.getBean(ReviewSessionRepository.class);
      var date = LocalDate.of(2026, 12, 19);

      var result = useCase.execute(Optional.of(date));

      assertEquals(date, result.date());
      assertTrue(repository.findByDate(date).isPresent());
    }
  }

  private AnnotationConfigApplicationContext createContext() {
    return new AnnotationConfigApplicationContext(
        ReviewSessionConfiguration.class,
        CardConfiguration.class,
        TimeConfiguration.class);
  }
}
