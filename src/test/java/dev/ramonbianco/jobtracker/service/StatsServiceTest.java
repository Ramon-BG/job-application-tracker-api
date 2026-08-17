package dev.ramonbianco.jobtracker.service;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.dto.stats.StatsResponse;
import dev.ramonbianco.jobtracker.repository.JobApplicationRepository;
import dev.ramonbianco.jobtracker.repository.StatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    @Test
    void summaryShouldReturnZeroedStatsWhenUserHasNoApplications() {
        StatsService service = new StatsService(jobApplicationRepository, statusHistoryRepository);
        when(jobApplicationRepository.countByStatusForUser(1L)).thenReturn(List.of());

        StatsResponse response = service.summary(1L);

        assertThat(response.totalApplications()).isZero();
        assertThat(response.responseRate()).isZero();
    }

    @Test
    void summaryShouldComputeRatesBasedOnStatusHistory() {
        StatsService service = new StatsService(jobApplicationRepository, statusHistoryRepository);

        when(jobApplicationRepository.countByStatusForUser(1L)).thenReturn(List.of(
                statusCount(ApplicationStatus.APPLIED, 6L),
                statusCount(ApplicationStatus.INTERVIEW, 3L),
                statusCount(ApplicationStatus.OFFER, 1L)
        ));
        when(statusHistoryRepository.countDistinctApplicationsEverReaching(anyLong(), anyCollection()))
                .thenReturn(5L, 4L, 1L);

        StatsResponse response = service.summary(1L);

        assertThat(response.totalApplications()).isEqualTo(10L);
        assertThat(response.responseRate()).isEqualTo(50.0);
        assertThat(response.interviewRate()).isEqualTo(40.0);
        assertThat(response.offerRate()).isEqualTo(10.0);
    }

    private JobApplicationRepository.StatusCount statusCount(ApplicationStatus status, Long total) {
        return new JobApplicationRepository.StatusCount() {
            @Override
            public ApplicationStatus getStatus() {
                return status;
            }

            @Override
            public Long getTotal() {
                return total;
            }
        };
    }
}
