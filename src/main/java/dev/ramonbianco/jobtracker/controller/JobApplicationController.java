package dev.ramonbianco.jobtracker.controller;

import dev.ramonbianco.jobtracker.domain.ApplicationStatus;
import dev.ramonbianco.jobtracker.dto.application.*;
import dev.ramonbianco.jobtracker.security.AppUserPrincipal;
import dev.ramonbianco.jobtracker.service.JobApplicationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    @PostMapping
    public ResponseEntity<JobApplicationResponse> create(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody JobApplicationRequest request
    ) {
        JobApplicationResponse response = jobApplicationService.create(principal.getUser(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<JobApplicationResponse>> list(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) Long companyId,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ResponseEntity.ok(jobApplicationService.list(principal.getId(), status, companyId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> getById(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(jobApplicationService.getById(principal.getId(), id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> update(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id,
            @RequestBody JobApplicationUpdateRequest request
    ) {
        return ResponseEntity.ok(jobApplicationService.update(principal.getId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id
    ) {
        jobApplicationService.delete(principal.getId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/status")
    public ResponseEntity<JobApplicationResponse> changeStatus(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        return ResponseEntity.ok(jobApplicationService.changeStatus(principal.getId(), id, request));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<StatusHistoryResponse>> history(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(jobApplicationService.getHistory(principal.getId(), id));
    }
}
