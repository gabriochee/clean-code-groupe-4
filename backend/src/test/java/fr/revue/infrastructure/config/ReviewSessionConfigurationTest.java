package fr.revue.infrastructure.config;

import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ReviewSessionConfigurationTest {

  @Test
  void shouldProvideInMemoryReviewSessionRepository() {
    try (var context = new AnnotationConfigApplicationContext(
        ReviewSessionConfiguration.class)) {

      var repository = context.getBean(
          ReviewSessionRepository.class);

      assertInstanceOf(
          InMemoryReviewSessionRepository.class,
          repository);
    }
  }
}
