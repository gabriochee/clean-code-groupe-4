package fr.revue.infrastructure.config;

import fr.revue.application.usecase.GetMetrics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class EvaluationConfiguration {

    @Bean
    public GetMetrics getMetrics() {
        return new GetMetrics();
    }
}
