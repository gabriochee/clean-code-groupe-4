package fr.revue.domain.model.review;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class ReviewSession {
  private final Set<UUID> proposedCardIds;
  private final Set<UUID> reviewedCardIds;
  private final LocalDate date;

  public LocalDate date() {
    return this.date;
  }

  public Set<UUID> proposedCardIds() {
    return this.proposedCardIds;
  }

  public Set<UUID> reviewedCardIds() {
    return this.reviewedCardIds;
  }

  public Set<UUID> pendingCardIds() {
    Set<UUID> pending = new HashSet<>(this.proposedCardIds);
    pending.removeAll(this.reviewedCardIds);
    return Set.copyOf(pending);
  }

  private ReviewSession(LocalDate date, Set<UUID> proposedCardIds) {
    this.date = Objects.requireNonNull(date);
    this.proposedCardIds = Set.copyOf(proposedCardIds);
    this.reviewedCardIds = Set.of();
  }

  public static ReviewSession start(LocalDate date, Set<UUID> proposedCardIds) {
    return new ReviewSession(date, proposedCardIds);
  }
}
