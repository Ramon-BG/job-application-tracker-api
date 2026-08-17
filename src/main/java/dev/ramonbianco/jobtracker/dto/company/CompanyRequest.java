package dev.ramonbianco.jobtracker.dto.company;

import jakarta.validation.constraints.NotBlank;

public record CompanyRequest(
        @NotBlank(message = "Nome da empresa é obrigatório")
        String name,

        String website
) {
}
