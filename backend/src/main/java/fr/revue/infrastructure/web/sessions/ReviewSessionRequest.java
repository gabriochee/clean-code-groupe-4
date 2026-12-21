package fr.revue.infrastructure.web.sessions;

import java.time.LocalDate;

public record ReviewSessionRequest(LocalDate date) {
}
