package fr.revue.domain.service;

import fr.revue.domain.model.card.Card;
import fr.revue.domain.model.card.Level;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReviewSchedulePolicyTest {

  private static final LocalDate ORIGIN = LocalDate.of(2026, 12, 19);

  private final ReviewSchedulePolicy policy = new ReviewSchedulePolicy(ORIGIN);

  @ParameterizedTest
  @CsvSource({
      "LEVEL_1, 1",
      "LEVEL_2, 2",
      "LEVEL_3, 3",
      "LEVEL_4, 5",
      "LEVEL_5, 8",
      "LEVEL_6, 13"
  })
  void shouldProposeCardAtScheduledInterval(Level level, int days) {
    var card = cardAtLevel(level);

    assertTrue(policy.isDue(card, ORIGIN.plusDays(days - 1)));
    assertTrue(policy.isDue(card, ORIGIN.plusDays(2 * days - 1)));

    if (days > 1) {
      assertFalse(policy.isDue(card, ORIGIN.plusDays(days - 2)));
    }
  }

  @Test
  void shouldNeverProposeStabilizedCard() {
    var card = cardAtLevel(Level.STABILIZED);

    assertFalse(policy.isDue(card, ORIGIN));
    assertFalse(policy.isDue(card, ORIGIN.plusDays(30)));
  }

  @Test
  void shouldNotProposeCardBeforeCalendarOrigin() {
    var card = cardAtLevel(Level.LEVEL_1);

    assertFalse(policy.isDue(card, ORIGIN.minusDays(1)));
  }

  private Card cardAtLevel(Level level) {
    var card = mock(Card.class);
    when(card.level()).thenReturn(level);
    return card;
  }
}
