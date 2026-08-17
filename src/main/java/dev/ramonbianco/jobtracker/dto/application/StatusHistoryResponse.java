package dev.ramonbianco.jobtracker.dto.application;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.domain.StatusHistory;

import java.time.Instant;

public record StatusHistoryResponse(
        Long id,
        ApplicationStatus status,
        String notes,
        Instant changedAt
) {
    public static StatusHistoryResponse from(StatusHistory history) {
        return new StatusHistoryResponse(history.getId(), history.getStatus(), history.getNotes(), history.getChangedAt());
    }
}
