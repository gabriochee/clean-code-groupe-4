package fr.revue.infrastructure.web.sessions;

import fr.revue.application.usecase.StartReviewSession;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/review-sessions")
public class ReviewSessionController {

  private final StartReviewSession startReviewSession;

  public ReviewSessionController(
      StartReviewSession startReviewSession) {
    this.startReviewSession = startReviewSession;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ReviewSessionResponse start(
      @RequestBody(required = false) ReviewSessionRequest request) {

    var date = Optional.ofNullable(request)
        .map(ReviewSessionRequest::date);

    return ReviewSessionResponse.fromDomain(
        startReviewSession.execute(date));
  }
}
