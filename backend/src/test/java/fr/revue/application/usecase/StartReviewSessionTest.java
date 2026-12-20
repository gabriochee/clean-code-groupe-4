package fr.revue.application.usecase;

import fr.revue.domain.exception.ReviewSessionAlreadyExistsException;
import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;
import fr.revue.domain.service.ReviewSchedulePolicy;
import fr.revue.infrastructure.persistence.InMemoryCardRepository;
import fr.revue.infrastructure.persistence.InMemoryReviewSessionRepository;
import fr.revue.domain.model.review.ReviewSession;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StartReviewSessionTest {

  private static final LocalDate TODAY = LocalDate.of(2026, 12, 19);

  private final Clock clock = Clock.fixed(
      Instant.parse("2026-12-19T12:00:00Z"),
      ZoneOffset.UTC);

  private final InMemoryCardRepository cards = new InMemoryCardRepository();

  private final InMemoryReviewSessionRepository sessions = new InMemoryReviewSessionRepository();

  private final StartReviewSession useCase = new StartReviewSession(
      cards,
      sessions,
      new ReviewSchedulePolicy(TODAY),
      clock);

  @Test
  void shouldStartSessionWithDueCards() {
    var dueCard = addCard(Level.LEVEL_1);
    addCard(Level.LEVEL_2);
    addCard(Level.STABILIZED);

    var result = useCase.execute(Optional.empty());

    assertEquals(TODAY, result.date());
    assertEquals(List.of(dueCard), result.cards());

    var stored = sessions.findByDate(TODAY).orElseThrow();

    assertEquals(Set.of(dueCard.id()), stored.proposedCardIds());
  }

  @Test
  void shouldUseRequestedDate() {
    var date = TODAY.plusDays(1);

    var result = useCase.execute(Optional.of(date));

    assertEquals(date, result.date());
  }

  @Test
  void shouldRejectSecondSessionForSameDate() {
    useCase.execute(Optional.empty());

    assertThrows(
        ReviewSessionAlreadyExistsException.class,
        () -> useCase.execute(Optional.empty()));
  }

  @Test
  void shouldAllowEmptySession() {
    var result = useCase.execute(Optional.empty());

    assertTrue(result.cards().isEmpty());
    assertTrue(sessions.findByDate(TODAY).isPresent());
  }

  @Test
  void shouldCarryOverUnreviewedCard() {
    var card = addCard(Level.LEVEL_2);

    var previousSession = ReviewSession.start(
        TODAY.plusDays(1),
        Set.of(card.id()));

    sessions.createIfAbsent(previousSession);

    var result = useCase.execute(
        Optional.of(TODAY.plusDays(4)));

    assertEquals(List.of(card), result.cards());
  }

  @Test
  void shouldNotCarryOverReviewedCard() {
    var card = addCard(Level.LEVEL_2);

    var previousSession = ReviewSession.start(
        TODAY.plusDays(1),
        Set.of(card.id())).markReviewed(card.id());

    sessions.createIfAbsent(previousSession);

    var result = useCase.execute(
        Optional.of(TODAY.plusDays(2)));

    assertTrue(result.cards().isEmpty());
  }

  @Test
  void shouldNotDuplicateDueAndPendingCard() {
    var card = addCard(Level.LEVEL_1);

    useCase.execute(Optional.of(TODAY));

    var result = useCase.execute(
        Optional.of(TODAY.plusDays(1)));

    assertEquals(List.of(card), result.cards());
  }

  @Test
  void shouldNotCarryOverStabilizedCard() {
    var card = addCard(Level.STABILIZED);

    sessions.createIfAbsent(
        ReviewSession.start(TODAY, Set.of(card.id())));

    var result = useCase.execute(
        Optional.of(TODAY.plusDays(1)));

    assertTrue(result.cards().isEmpty());
  }

  private Card addCard(Level level) {
    var card = mock(Card.class);

    when(card.id()).thenReturn(UUID.randomUUID());
    when(card.level()).thenReturn(level);

    cards.save(card);

    return card;
  }
}
