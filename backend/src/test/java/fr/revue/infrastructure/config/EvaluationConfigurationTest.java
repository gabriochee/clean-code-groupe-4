package fr.revue.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.application.usecase.EvaluateMeasure;
import fr.revue.application.usecase.GetMetrics;
import fr.revue.application.usecase.ReviewCard;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class EvaluationConfigurationTest {

    @Test
    void provides_the_evaluation_use_cases() {
        try (var context = new AnnotationConfigApplicationContext(
                CardConfiguration.class,
                ReviewSessionConfiguration.class,
                TimeConfiguration.class,
                EvaluationConfiguration.class)) {

            assertThat(context.getBean(GetMetrics.class)).isNotNull();
            assertThat(context.getBean(EvaluateMeasure.class)).isNotNull();
            assertThat(context.getBean(ReviewCard.class)).isNotNull();
        }
    }
}
