package fr.revue.domain.model.review;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReviewSessionTest {

  @Test
  void shouldStartWithAllProposedCardsPending() {
    var date = LocalDate.of(2026, 12, 19);
    var cardId = UUID.randomUUID();

    var session = ReviewSession.start(date, Set.of(cardId));

    assertEquals(date, session.date());
    assertEquals(Set.of(cardId), session.proposedCardIds());
    assertEquals(Set.of(), session.reviewedCardIds());
    assertEquals(Set.of(cardId), session.pendingCardIds());
  }
}
