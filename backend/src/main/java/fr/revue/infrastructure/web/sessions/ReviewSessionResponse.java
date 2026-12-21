package fr.revue.infrastructure.web.sessions;

import fr.revue.application.usecase.StartedReviewSession;
import fr.revue.infrastructure.web.cards.CardResponse;

import java.time.LocalDate;
import java.util.List;

public record ReviewSessionResponse(
    LocalDate date,
    List<CardResponse> cards) {

  public static ReviewSessionResponse fromDomain(
      StartedReviewSession session) {

    return new ReviewSessionResponse(
        session.date(),
        session.cards().stream()
            .map(CardResponse::fromDomain)
            .toList());
  }
}
