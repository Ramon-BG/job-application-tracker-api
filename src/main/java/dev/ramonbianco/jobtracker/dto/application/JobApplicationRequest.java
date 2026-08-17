package dev.ramonbianco.jobtracker.dto.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record JobApplicationRequest(
        @NotBlank(message = "Nome da empresa é obrigatório")
        String companyName,

        @NotBlank(message = "Cargo é obrigatório")
        String position,

        String jobUrl,

        String source,

        String notes,

        @NotNull(message = "Data da candidatura é obrigatória")
        LocalDate appliedDate
) {
}
