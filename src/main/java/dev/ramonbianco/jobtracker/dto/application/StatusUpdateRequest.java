package dev.ramonbianco.jobtracker.dto.application;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "Status é obrigatório")
        ApplicationStatus status,

        String notes
) {
}
