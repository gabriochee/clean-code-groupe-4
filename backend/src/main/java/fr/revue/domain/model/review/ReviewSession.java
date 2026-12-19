package fr.revue.domain.model.review;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import fr.revue.domain.exception.CardNotReviewableException;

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

  private ReviewSession(
      LocalDate date,
      Set<UUID> proposedCardIds,
      Set<UUID> reviewedCardIds) {
    this.date = Objects.requireNonNull(date);
    this.proposedCardIds = Set.copyOf(proposedCardIds);
    this.reviewedCardIds = Set.copyOf(reviewedCardIds);
  }

  public static ReviewSession start(LocalDate date, Set<UUID> proposedCardIds) {
    return new ReviewSession(date, proposedCardIds, Set.of());
  }

  public boolean isPending(UUID cardId) {
    return proposedCardIds.contains(cardId)
        && !reviewedCardIds.contains(cardId);
  }

  public ReviewSession markReviewed(UUID cardId) {
    if (!isPending(cardId)) {
      throw new CardNotReviewableException(
          "Card is not pending in this review session: " + cardId);
    }

    Set<UUID> reviewed = new HashSet<>(reviewedCardIds);
    reviewed.add(cardId);

    return new ReviewSession(date, proposedCardIds, reviewed);
  }
}
