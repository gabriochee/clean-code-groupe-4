package fr.revue.domain.port;

import fr.revue.domain.model.review.ReviewSession;

import java.time.LocalDate;
import java.util.Optional;

public interface ReviewSessionRepository {

  Optional<ReviewSession> findByDate(LocalDate date);

  Optional<ReviewSession> findLatestBefore(LocalDate date);

  boolean createIfAbsent(ReviewSession session);

  void save(ReviewSession session);
}
