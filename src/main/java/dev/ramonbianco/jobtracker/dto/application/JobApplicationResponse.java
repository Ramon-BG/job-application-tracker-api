package dev.ramonbianco.jobtracker.dto.application;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.domain.JobApplication;

import java.time.Instant;
import java.time.LocalDate;

public record JobApplicationResponse(
        Long id,
        String companyName,
        String position,
        String jobUrl,
        String source,
        String notes,
        ApplicationStatus status,
        LocalDate appliedDate,
        Instant createdAt,
        Instant updatedAt
) {
    public static JobApplicationResponse from(JobApplication ja) {
        return new JobApplicationResponse(
                ja.getId(),
                ja.getCompany().getName(),
                ja.getPosition(),
                ja.getJobUrl(),
                ja.getSource(),
                ja.getNotes(),
                ja.getStatus(),
                ja.getAppliedDate(),
                ja.getCreatedAt(),
                ja.getUpdatedAt()
        );
    }
}
