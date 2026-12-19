package fr.revue.infrastructure.config;

import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class ReviewSessionConfiguration {

  @Bean
  public ReviewSessionRepository reviewSessionRepository() {
    return new InMemoryReviewSessionRepository();
  }
}
