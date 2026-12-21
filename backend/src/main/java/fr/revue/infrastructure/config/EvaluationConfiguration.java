package fr.revue.infrastructure.config;

import fr.revue.application.usecase.EvaluateMeasure;
import fr.revue.application.usecase.GetMetrics;
import fr.revue.application.usecase.ReviewCard;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.domain.service.EvaluationPolicy;
import fr.revue.domain.service.LevelProgressionPolicy;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class EvaluationConfiguration {

    @Bean
    public GetMetrics getMetrics() {
        return new GetMetrics();
    }

    @Bean
    public EvaluationPolicy evaluationPolicy() {
        return new EvaluationPolicy();
    }

    @Bean
    public LevelProgressionPolicy levelProgressionPolicy() {
        return new LevelProgressionPolicy();
    }

    @Bean
    public EvaluateMeasure evaluateMeasure(CardRepository cardRepository, EvaluationPolicy evaluationPolicy) {
        return new EvaluateMeasure(cardRepository, evaluationPolicy);
    }

    @Bean
    public ReviewCard reviewCard(
            CardRepository cardRepository,
            ReviewSessionRepository reviewSessionRepository,
            EvaluationPolicy evaluationPolicy,
            LevelProgressionPolicy levelProgressionPolicy,
            Clock clock) {
        return new ReviewCard(cardRepository, reviewSessionRepository, evaluationPolicy, levelProgressionPolicy, clock);
    }
}
