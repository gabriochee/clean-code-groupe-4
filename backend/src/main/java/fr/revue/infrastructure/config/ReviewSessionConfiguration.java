package fr.revue.infrastructure.config;

import fr.revue.application.usecase.StartReviewSession;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.domain.service.ReviewSchedulePolicy;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.LocalDate;

@Configuration(proxyBeanMethods = false)
public class ReviewSessionConfiguration {

  @Bean
  public ReviewSessionRepository reviewSessionRepository() {
    return new InMemoryReviewSessionRepository();
  }

  @Bean
  public ReviewSchedulePolicy reviewSchedulePolicy(
      @Value("${review.calendar-origin:1970-01-01}") String calendarOrigin) {
    return new ReviewSchedulePolicy(LocalDate.parse(calendarOrigin));
  }

  @Bean
  public StartReviewSession startReviewSession(
      CardRepository cardRepository,
      ReviewSessionRepository sessionRepository,
      ReviewSchedulePolicy schedulePolicy,
      Clock clock) {
    return new StartReviewSession(
        cardRepository,
        sessionRepository,
        schedulePolicy,
        clock);
  }
}
