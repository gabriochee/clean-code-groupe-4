package fr.revue.infrastructure.web.error;

import fr.revue.domain.exception.CardNotFoundException;
import fr.revue.domain.exception.CardNotReviewableException;
import fr.revue.domain.exception.InvalidInputException;
import fr.revue.domain.exception.ReviewSessionAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String UNREADABLE_REQUEST_MESSAGE = "Request body is missing or malformed";

    @ExceptionHandler({InvalidInputException.class, CardNotReviewableException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(CardNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(CardNotFoundException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(ReviewSessionAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleConflict(ReviewSessionAlreadyExistsException exception) {
        return error(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableRequest() {
        return error(HttpStatus.BAD_REQUEST, UNREADABLE_REQUEST_MESSAGE);
    }

    private static ResponseEntity<ErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(message));
    }
}
