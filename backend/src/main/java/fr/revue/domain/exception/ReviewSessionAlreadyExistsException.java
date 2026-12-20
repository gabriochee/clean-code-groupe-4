package fr.revue.domain.exception;

import java.time.LocalDate;

public final class ReviewSessionAlreadyExistsException
    extends RuntimeException {

  public ReviewSessionAlreadyExistsException(LocalDate date) {
    super("A review session already exists for date: " + date);
  }
}
