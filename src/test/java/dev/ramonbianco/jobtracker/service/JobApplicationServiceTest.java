package dev.ramonbianco.jobtracker.service;

import dev.ramonbianco.jobtracker.domain.*;
import dev.ramonbianco.jobtracker.dto.application.JobApplicationRequest;
import dev.ramonbianco.jobtracker.dto.application.JobApplicationResponse;
import dev.ramonbianco.jobtracker.dto.application.StatusUpdateRequest;
import dev.ramonbianco.jobtracker.exception.ResourceNotFoundException;
import dev.ramonbianco.jobtracker.repository.JobApplicationRepository;
import dev.ramonbianco.jobtracker.repository.StatusHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    private JobApplicationRepository jobApplicationRepository;

    @Mock
    private StatusHistoryRepository statusHistoryRepository;

    @Mock
    private CompanyService companyService;

    private JobApplicationService service;

    private User user;
    private Company company;

    @BeforeEach
    void setUp() {
        service = new JobApplicationService(jobApplicationRepository, statusHistoryRepository, companyService);

        user = User.builder().id(1L).name("Ramon").email("ramon@example.com").passwordHash("hash").build();
        company = Company.builder().id(10L).name("Acme Corp").build();
    }

    @Test
    void createShouldPersistApplicationWithAppliedStatusAndRecordHistory() {
        JobApplicationRequest request = new JobApplicationRequest(
                "Acme Corp", "Desenvolvedor Backend", "https://acme.com/vaga", "LinkedIn", null, LocalDate.now());

        when(companyService.findOrCreateByName("Acme Corp")).thenReturn(company);
        when(jobApplicationRepository.save(any(JobApplication.class)))
                .thenAnswer(invocation -> {
                    JobApplication arg = invocation.getArgument(0);
                    arg.setId(100L);
                    return arg;
                });

        JobApplicationResponse response = service.create(user, request);

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.status()).isEqualTo(ApplicationStatus.APPLIED);
        assertThat(response.companyName()).isEqualTo("Acme Corp");

        verify(statusHistoryRepository).save(any(StatusHistory.class));
    }

    @Test
    void changeStatusShouldUpdateApplicationAndRecordNewHistoryEntry() {
        JobApplication application = JobApplication.builder()
                .id(5L).user(user).company(company).position("Dev")
                .status(ApplicationStatus.APPLIED).appliedDate(LocalDate.now())
                .build();

        when(jobApplicationRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(application));
        when(jobApplicationRepository.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        StatusUpdateRequest request = new StatusUpdateRequest(ApplicationStatus.INTERVIEW, "Entrevista marcada");
        JobApplicationResponse response = service.changeStatus(1L, 5L, request);

        assertThat(response.status()).isEqualTo(ApplicationStatus.INTERVIEW);

        ArgumentCaptor<StatusHistory> captor = ArgumentCaptor.forClass(StatusHistory.class);
        verify(statusHistoryRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ApplicationStatus.INTERVIEW);
        assertThat(captor.getValue().getNotes()).isEqualTo("Entrevista marcada");
    }

    @Test
    void getByIdShouldThrowWhenApplicationDoesNotBelongToUser() {
        when(jobApplicationRepository.findByIdAndUserId(anyLong(), anyLong())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteShouldRemoveOwnedApplication() {
        JobApplication application = JobApplication.builder().id(5L).user(user).company(company).build();
        when(jobApplicationRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(application));

        service.delete(1L, 5L);

        verify(jobApplicationRepository).delete(application);
    }
}
