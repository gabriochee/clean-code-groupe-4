package fr.revue.infrastructure.persistence;

import fr.revue.domain.model.review.ReviewSession;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryReviewSessionRepositoryTest {

  private InMemoryReviewSessionRepository repository;
  private static final LocalDate DATE = LocalDate.of(2026, 12, 19);

  @BeforeEach
  void setUp() {
    repository = new InMemoryReviewSessionRepository();
  }

  @Test
  void shouldCreateAndRetrieveSession() {
    var cardId = UUID.randomUUID();
    var session = ReviewSession.start(DATE, Set.of(cardId));

    assertTrue(repository.createIfAbsent(session));

    var stored = repository.findByDate(DATE).orElseThrow();

    assertEquals(DATE, stored.date());
    assertEquals(Set.of(cardId), stored.proposedCardIds());
  }

  @Test
  void shouldReturnEmptyWhenSessionDoesNotExist() {
    assertTrue(repository.findByDate(DATE).isEmpty());
  }

  @Test
  void shouldRejectDuplicateSessionWithoutReplacingIt() {
    var cardId = UUID.randomUUID();
    var first = ReviewSession.start(DATE, Set.of(cardId));
    var second = ReviewSession.start(DATE, Set.of());

    repository.createIfAbsent(first);

    assertFalse(repository.createIfAbsent(second));

    var stored = repository.findByDate(DATE).orElseThrow();
    assertEquals(Set.of(cardId), stored.proposedCardIds());
  }

  @Test
  void shouldFindLatestSessionStrictlyBeforeDate() {
    repository.createIfAbsent(
        ReviewSession.start(DATE.minusDays(5), Set.of()));
    repository.createIfAbsent(
        ReviewSession.start(DATE.minusDays(2), Set.of()));
    repository.createIfAbsent(
        ReviewSession.start(DATE, Set.of()));

    var latest = repository.findLatestBefore(DATE).orElseThrow();

    assertEquals(DATE.minusDays(2), latest.date());
  }

  @Test
  void shouldReturnEmptyWhenNoPreviousSessionExists() {
    repository.createIfAbsent(
        ReviewSession.start(DATE, Set.of()));

    assertTrue(repository.findLatestBefore(DATE).isEmpty());
  }

  @Test
  void shouldSaveUpdatedSession() {
    var cardId = UUID.randomUUID();
    var session = ReviewSession.start(DATE, Set.of(cardId));

    repository.createIfAbsent(session);
    repository.save(session.markReviewed(cardId));

    var stored = repository.findByDate(DATE).orElseThrow();

    assertEquals(Set.of(cardId), stored.reviewedCardIds());
  }

  @Test
  void shouldRejectSavingUnknownSession() {
    var session = ReviewSession.start(DATE, Set.of());

    assertThrows(
        IllegalStateException.class,
        () -> repository.save(session));
  }
}
