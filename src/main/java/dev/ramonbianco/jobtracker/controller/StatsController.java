package dev.ramonbianco.jobtracker.controller;

import dev.ramonbianco.jobtracker.dto.stats.StatsResponse;
import dev.ramonbianco.jobtracker.security.AppUserPrincipal;
import dev.ramonbianco.jobtracker.service.StatsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "Estatísticas")
public class StatsController {

    private final StatsService statsService;

    @GetMapping("/summary")
    public ResponseEntity<StatsResponse> summary(@AuthenticationPrincipal AppUserPrincipal principal) {
        return ResponseEntity.ok(statsService.summary(principal.getId()));
    }
}
