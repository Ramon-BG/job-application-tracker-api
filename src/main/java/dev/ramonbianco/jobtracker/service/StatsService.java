package dev.ramonbianco.jobtracker.service;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.dto.stats.StatsResponse;
import dev.ramonbianco.jobtracker.repository.JobApplicationRepository;
import dev.ramonbianco.jobtracker.repository.StatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private static final List<ApplicationStatus> RESPONDED_STATUSES = List.of(
            ApplicationStatus.SCREENING, ApplicationStatus.TECHNICAL_TEST,
            ApplicationStatus.INTERVIEW, ApplicationStatus.OFFER, ApplicationStatus.REJECTED);

    private static final List<ApplicationStatus> INTERVIEW_STATUSES = List.of(
            ApplicationStatus.INTERVIEW, ApplicationStatus.TECHNICAL_TEST, ApplicationStatus.OFFER);

    private static final List<ApplicationStatus> OFFER_STATUSES = List.of(ApplicationStatus.OFFER);

    private final JobApplicationRepository jobApplicationRepository;
    private final StatusHistoryRepository statusHistoryRepository;

    public StatsResponse summary(Long userId) {
        List<JobApplicationRepository.StatusCount> counts = jobApplicationRepository.countByStatusForUser(userId);

        Map<ApplicationStatus, Long> byStatusEnum = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus status : ApplicationStatus.values()) {
            byStatusEnum.put(status, 0L);
        }
        long total = 0;
        for (JobApplicationRepository.StatusCount count : counts) {
            byStatusEnum.put(count.getStatus(), count.getTotal());
            total += count.getTotal();
        }

        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatusEnum.forEach((status, count) -> byStatus.put(status.name(), count));

        if (total == 0) {
            return new StatsResponse(0, byStatus, 0.0, 0.0, 0.0);
        }

        long everReachedResponse = statusHistoryRepository.countDistinctApplicationsEverReaching(userId, RESPONDED_STATUSES);
        long everReachedInterview = statusHistoryRepository.countDistinctApplicationsEverReaching(userId, INTERVIEW_STATUSES);
        long everReachedOffer = statusHistoryRepository.countDistinctApplicationsEverReaching(userId, OFFER_STATUSES);

        return new StatsResponse(
                total,
                byStatus,
                percentage(everReachedResponse, total),
                percentage(everReachedInterview, total),
                percentage(everReachedOffer, total)
        );
    }

    private double percentage(long part, long total) {
        return Math.round((part * 10000.0 / total)) / 100.0;
    }
}
