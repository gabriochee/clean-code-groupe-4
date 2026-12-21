package fr.revue.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.application.usecase.GetMetrics;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class EvaluationConfigurationTest {

    @Test
    void provides_the_get_metrics_use_case() {
        try (var context = new AnnotationConfigApplicationContext(EvaluationConfiguration.class)) {
            assertThat(context.getBean(GetMetrics.class)).isNotNull();
        }
    }
}
