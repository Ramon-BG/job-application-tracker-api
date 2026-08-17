package dev.ramonbianco.jobtracker.service;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.domain.Company;
import dev.ramonbianco.jobtracker.domain.JobApplication;
import dev.ramonbianco.jobtracker.domain.StatusHistory;
import dev.ramonbianco.jobtracker.domain.User;
import dev.ramonbianco.jobtracker.dto.application.JobApplicationRequest;
import dev.ramonbianco.jobtracker.dto.application.JobApplicationResponse;
import dev.ramonbianco.jobtracker.dto.application.JobApplicationUpdateRequest;
import dev.ramonbianco.jobtracker.dto.application.StatusHistoryResponse;
import dev.ramonbianco.jobtracker.dto.application.StatusUpdateRequest;
import dev.ramonbianco.jobtracker.exception.ResourceNotFoundException;
import dev.ramonbianco.jobtracker.repository.JobApplicationRepository;
import dev.ramonbianco.jobtracker.repository.JobApplicationSpecifications;
import dev.ramonbianco.jobtracker.repository.StatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final StatusHistoryRepository statusHistoryRepository;
    private final CompanyService companyService;

    @Transactional
    public JobApplicationResponse create(User user, JobApplicationRequest request) {
        Company company = companyService.findOrCreateByName(request.companyName());

        JobApplication application = JobApplication.builder()
                .user(user)
                .company(company)
                .position(request.position())
                .jobUrl(request.jobUrl())
                .source(request.source())
                .notes(request.notes())
                .appliedDate(request.appliedDate())
                .status(ApplicationStatus.APPLIED)
                .build();

        JobApplication saved = jobApplicationRepository.save(application);
        recordStatusChange(saved, ApplicationStatus.APPLIED, "Candidatura registrada");

        return JobApplicationResponse.from(saved);
    }

    public Page<JobApplicationResponse> list(Long userId, ApplicationStatus status, Long companyId, Pageable pageable) {
        Specification<JobApplication> spec = Specification
                .where(JobApplicationSpecifications.belongsToUser(userId))
                .and(JobApplicationSpecifications.hasStatus(status))
                .and(JobApplicationSpecifications.hasCompanyId(companyId));

        return jobApplicationRepository.findAll(spec, pageable).map(JobApplicationResponse::from);
    }

    public JobApplicationResponse getById(Long userId, Long id) {
        return JobApplicationResponse.from(findOwnedOrThrow(userId, id));
    }

    @Transactional
    public JobApplicationResponse update(Long userId, Long id, JobApplicationUpdateRequest request) {
        JobApplication application = findOwnedOrThrow(userId, id);

        if (request.position() != null) application.setPosition(request.position());
        if (request.jobUrl() != null) application.setJobUrl(request.jobUrl());
        if (request.source() != null) application.setSource(request.source());
        if (request.notes() != null) application.setNotes(request.notes());

        return JobApplicationResponse.from(jobApplicationRepository.save(application));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        JobApplication application = findOwnedOrThrow(userId, id);
        jobApplicationRepository.delete(application);
    }

    @Transactional
    public JobApplicationResponse changeStatus(Long userId, Long id, StatusUpdateRequest request) {
        JobApplication application = findOwnedOrThrow(userId, id);
        application.setStatus(request.status());
        JobApplication saved = jobApplicationRepository.save(application);
        recordStatusChange(saved, request.status(), request.notes());
        return JobApplicationResponse.from(saved);
    }

    public List<StatusHistoryResponse> getHistory(Long userId, Long id) {
        findOwnedOrThrow(userId, id);
        return statusHistoryRepository.findAllByJobApplicationIdOrderByChangedAtAsc(id).stream()
                .map(StatusHistoryResponse::from)
                .toList();
    }

    private void recordStatusChange(JobApplication application, ApplicationStatus status, String notes) {
        statusHistoryRepository.save(StatusHistory.builder()
                .jobApplication(application)
                .status(status)
                .notes(notes)
                .build());
    }

    private JobApplication findOwnedOrThrow(Long userId, Long id) {
        return jobApplicationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada: " + id));
    }
}
