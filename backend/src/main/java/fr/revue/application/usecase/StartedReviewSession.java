package fr.revue.application.usecase;

import fr.revue.domain.model.card.Card;

import java.time.LocalDate;
import java.util.List;

public record StartedReviewSession(LocalDate date, List<Card> cards) {

  public StartedReviewSession {
    cards = List.copyOf(cards);
  }
}
