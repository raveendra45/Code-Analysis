package com.inspector.api.controller;

import com.inspector.domain.model.Report;
import com.inspector.domain.model.Scan;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.ScanRepository;
import com.inspector.exception.ResourceNotFoundException;
import com.inspector.service.report.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ScanRepository scanRepository;

    @GetMapping("/{scanId}/download/pdf")
    public ResponseEntity<?> getPdfDownloadUrl(
            @PathVariable UUID scanId,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        Scan scan = scanRepository.findById(scanId)
                .orElseThrow(() -> new ResourceNotFoundException("Scan", scanId.toString()));

        if (!scan.getProject().getUser().getId().equals(user.getId())) {
             return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (scan.getStatus() != com.inspector.domain.enums.ScanStatus.COMPLETED) {
            return ResponseEntity.badRequest().body(Map.of("message", "Scan is not completed yet"));
        }

        Report report = reportService.getOrCreatePdfReport(scanId);
        
        return ResponseEntity.ok(Map.of(
                "downloadUrl", report.getDownloadUrl(),
                "expiresAt", report.getExpiresAt()
        ));
    }

    private final com.inspector.domain.repository.UserRepository userRepository;
    private User fetchDomainUser(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }
}
