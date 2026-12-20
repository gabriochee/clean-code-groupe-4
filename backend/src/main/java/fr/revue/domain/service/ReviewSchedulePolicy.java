package fr.revue.domain.service;

import fr.revue.domain.model.card.Card;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class ReviewSchedulePolicy {

  private final LocalDate calendarOrigin;

  public ReviewSchedulePolicy(LocalDate calendarOrigin) {
    this.calendarOrigin = Objects.requireNonNull(calendarOrigin);
  }

  public boolean isDue(Card card, LocalDate date) {
    var level = card.level();

    if (level.isStabilized() || date.isBefore(calendarOrigin)) {
      return false;
    }

    long dayNumber = ChronoUnit.DAYS.between(calendarOrigin, date) + 1;

    return dayNumber % level.reviewIntervalInDays() == 0;
  }
}
