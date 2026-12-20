package fr.revue.application.usecase;

import fr.revue.domain.exception.ReviewSessionAlreadyExistsException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.review.ReviewSession;
import fr.revue.domain.port.CardRepository;
import fr.revue.domain.port.ReviewSessionRepository;
import fr.revue.domain.service.ReviewSchedulePolicy;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.UUID;

public final class StartReviewSession {

  private final CardRepository cardRepository;
  private final ReviewSessionRepository sessionRepository;
  private final ReviewSchedulePolicy schedulePolicy;
  private final Clock clock;

  public StartReviewSession(
      CardRepository cardRepository,
      ReviewSessionRepository sessionRepository,
      ReviewSchedulePolicy schedulePolicy,
      Clock clock) {
    this.cardRepository = cardRepository;
    this.sessionRepository = sessionRepository;
    this.schedulePolicy = schedulePolicy;
    this.clock = clock;
  }

  public StartedReviewSession execute(Optional<LocalDate> requestedDate) {
    var date = requestedDate.orElseGet(() -> LocalDate.now(clock));

    var pendingCardIds = pendingCardsFromPreviousSession(date);

    var cards = cardRepository.findAll().stream()
        .filter(card -> !card.level().isStabilized())
        .filter(card -> pendingCardIds.contains(card.id())
            || schedulePolicy.isDue(card, date))
        .toList();

    var cardIds = cards.stream()
        .map(Card::id)
        .collect(Collectors.toSet());

    var session = ReviewSession.start(date, cardIds);

    if (!sessionRepository.createIfAbsent(session)) {
      throw new ReviewSessionAlreadyExistsException(date);
    }

    return new StartedReviewSession(date, cards);
  }

  private Set<UUID> pendingCardsFromPreviousSession(LocalDate date) {
    return sessionRepository.findLatestBefore(date)
        .map(ReviewSession::pendingCardIds)
        .orElseGet(Set::of);
  }
}
