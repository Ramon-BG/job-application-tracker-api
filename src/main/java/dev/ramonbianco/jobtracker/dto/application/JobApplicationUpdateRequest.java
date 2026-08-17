package dev.ramonbianco.jobtracker.dto.application;

public record JobApplicationUpdateRequest(
        String position,
        String jobUrl,
        String source,
        String notes
) {
}
