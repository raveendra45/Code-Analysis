package com.inspector.api.controller;

import com.inspector.api.dto.response.ScanResponse;
import com.inspector.api.mapper.ScanMapper;
import com.inspector.domain.enums.SourceType;
import com.inspector.domain.model.Project;
import com.inspector.domain.model.Scan;
import com.inspector.domain.model.Subscription;
import com.inspector.domain.model.User;
import com.inspector.domain.repository.ProjectRepository;
import com.inspector.domain.repository.ScanRepository;
import com.inspector.domain.repository.SubscriptionRepository;
import com.inspector.exception.InspectorException;
import com.inspector.exception.ResourceNotFoundException;
import com.inspector.exception.ScanLimitExceededException;
import com.inspector.service.analysis.AnalysisOrchestrator;
import com.inspector.service.storage.S3StorageService;
import com.inspector.service.upload.GitHubCloneService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@RestController
@RequestMapping("/api/v1/scans")
@RequiredArgsConstructor
public class ScanController {

    private final ScanRepository scanRepository;
    private final ProjectRepository projectRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final AnalysisOrchestrator analysisOrchestrator;
    private final S3StorageService s3StorageService;
    private final GitHubCloneService gitHubCloneService;
    private final ScanMapper scanMapper;

    @PostMapping("/{projectId}/trigger")
    public ResponseEntity<ScanResponse> triggerScan(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());

        Project project = projectRepository.findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));

        Subscription sub = subscriptionRepository.findByUserId(user.getId())
                .orElseThrow(() -> new InspectorException("No subscription found", HttpStatus.INTERNAL_SERVER_ERROR));

        if (!sub.canScan()) {
            throw new ScanLimitExceededException("Monthly scan limit reached for your plan. Please upgrade.");
        }

        // Increment usage
        if (sub.getScansLimit() != -1) {
            sub.incrementScanCount();
            subscriptionRepository.save(sub);
        }

        Scan scan = Scan.builder()
                .project(project)
                .triggeredBy(user)
                .build();
        scan = scanRepository.save(scan);

        // Fetch source and execute async
        try {
            Path extractDir = Files.createTempDirectory("scan-" + scan.getId());

            if (project.getSourceType() == SourceType.ZIP) {
                InputStream zipStream = s3StorageService.downloadFile(project.getS3Key());
                extractZip(zipStream, extractDir);
            } else {
                InputStream zipStream = gitHubCloneService.downloadRepositoryZip(project.getSourceUrl());
                extractZip(zipStream, extractDir);
            }

            analysisOrchestrator.executeScanAsync(scan, extractDir.toString());

        } catch (Exception e) {
            scan.setStatus(com.inspector.domain.enums.ScanStatus.FAILED);
            scan.setErrorMessage("Failed to prepare workspace: " + e.getMessage());
            scanRepository.save(scan);
        }

        return ResponseEntity.accepted().body(scanMapper.toDto(scan));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScanResponse> getScan(
            @PathVariable UUID id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        Scan scan = scanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Scan", id.toString()));

        if (!scan.getProject().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(scanMapper.toDto(scan));
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<Page<ScanResponse>> listProjectScans(
            @PathVariable UUID projectId,
            Pageable pageable,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        User user = fetchDomainUser(springUser.getUsername());
        Project project = projectRepository.findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));

        return ResponseEntity.ok(scanRepository.findByProjectId(project.getId(), pageable).map(scanMapper::toDto));
    }

    private void extractZip(InputStream zipStream, Path extractDir) throws Exception {
        try (ZipInputStream zis = new ZipInputStream(zipStream)) {
            ZipEntry zipEntry = zis.getNextEntry();
            while (zipEntry != null) {
                Path newFilePath = extractDir.resolve(zipEntry.getName());
                if (!newFilePath.normalize().startsWith(extractDir.normalize())) {
                    throw new InspectorException("Bad zip entry", HttpStatus.BAD_REQUEST);
                }
                if (zipEntry.isDirectory()) {
                    Files.createDirectories(newFilePath);
                } else {
                    if (newFilePath.getParent() != null) Files.createDirectories(newFilePath.getParent());
                    Files.copy(zis, newFilePath);
                }
                zipEntry = zis.getNextEntry();
            }
        }
    }

    // Helper
    private final com.inspector.domain.repository.UserRepository userRepository;
    private User fetchDomainUser(String email) {
        return userRepository.findByEmail(email).orElseThrow();
    }
}
