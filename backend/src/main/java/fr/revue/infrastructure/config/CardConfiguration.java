package fr.revue.infrastructure.config;

import fr.revue.application.usecase.CreateCard;
import fr.revue.application.usecase.GetCards;
import fr.revue.domain.port.CardRepository;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.persistence.InitialCards;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class CardConfiguration {

    @Bean
    public CardRepository cardRepository() {
        CardRepository repository = new InMemoryCardRepository();
        InitialCards.all().forEach(repository::save);
        return repository;
    }

    @Bean
    public CreateCard createCard(CardRepository cardRepository) {
        return new CreateCard(cardRepository);
    }

    @Bean
    public GetCards getCards(CardRepository cardRepository) {
        return new GetCards(cardRepository);
    }
}
