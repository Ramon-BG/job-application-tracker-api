package dev.ramonbianco.jobtracker.dto.stats;

import java.util.Map;

public record StatsResponse(
        long totalApplications,
        Map<String, Long> byStatus,
        double responseRate,
        double interviewRate,
        double offerRate
) {
}
