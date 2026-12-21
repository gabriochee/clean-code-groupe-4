package fr.revue.infrastructure.config;

import static org.assertj.core.api.Assertions.assertThat;

import fr.revue.application.usecase.CreateCard;
import fr.revue.application.usecase.GetCards;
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

    @Test
    void provides_the_card_use_cases() {
        try (var context = new AnnotationConfigApplicationContext(CardConfiguration.class)) {
            assertThat(context.getBean(CreateCard.class)).isNotNull();
            assertThat(context.getBean(GetCards.class)).isNotNull();
        }
    }
}
