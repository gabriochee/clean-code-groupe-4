package fr.revue.domain.exception;

public final class CardNotReviewableException extends RuntimeException {
  public CardNotReviewableException(String message) {
    super(message);
  }
}
