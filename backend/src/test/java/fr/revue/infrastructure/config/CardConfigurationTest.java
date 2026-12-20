package fr.revue.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.domain.port.CardRepository;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.persistence.InitialCards;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class CardConfigurationTest {

    @Test
    void provides_an_in_memory_repository_filled_with_the_initial_cards() {
        try (var context = new AnnotationConfigApplicationContext(CardConfiguration.class)) {
            CardRepository repository = context.getBean(CardRepository.class);

            assertThat(repository).isInstanceOf(InMemoryCardRepository.class);
            assertThat(repository.findAll()).hasSize(InitialCards.all().size());
        }
    }
}
