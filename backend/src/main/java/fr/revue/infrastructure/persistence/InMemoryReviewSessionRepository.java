package fr.revue.infrastructure.persistence;

import fr.revue.domain.model.review.ReviewSession;
import fr.revue.domain.port.ReviewSessionRepository;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public final class InMemoryReviewSessionRepository
    implements ReviewSessionRepository {

  private final ConcurrentNavigableMap<LocalDate, ReviewSession> sessions = new ConcurrentSkipListMap<>();

  @Override
  public Optional<ReviewSession> findByDate(LocalDate date) {
    return Optional.ofNullable(sessions.get(date));
  }

  @Override
  public Optional<ReviewSession> findLatestBefore(LocalDate date) {
    return Optional.ofNullable(sessions.lowerEntry(date))
        .map(Map.Entry::getValue);
  }

  @Override
  public boolean createIfAbsent(ReviewSession session) {
    return sessions.putIfAbsent(session.date(), session) == null;
  }

  @Override
  public void save(ReviewSession session) {
    if (sessions.replace(session.date(), session) == null) {
      throw new IllegalStateException(
          "No existing session for date: " + session.date());
    }
  }
}
