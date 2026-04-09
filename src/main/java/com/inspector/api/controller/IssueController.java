package com.inspector.api.controller;

import com.inspector.api.dto.response.IssueResponse;
import com.inspector.api.mapper.IssueMapper;
import com.inspector.domain.model.Issue;
import com.inspector.domain.model.Scan;
import com.inspector.domain.repository.IssueRepository;
import com.inspector.domain.repository.ScanRepository;
import com.inspector.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/issues")
@RequiredArgsConstructor
public class IssueController {

    private final IssueRepository issueRepository;
    private final ScanRepository scanRepository;
    private final IssueMapper issueMapper;

    @GetMapping("/scan/{scanId}")
    public ResponseEntity<List<IssueResponse>> getScanIssues(
            @PathVariable UUID scanId,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        Scan scan = scanRepository.findById(scanId)
                .orElseThrow(() -> new ResourceNotFoundException("Scan", scanId.toString()));

        // Security check
        if (!scan.getProject().getUser().getEmail().equals(springUser.getUsername())) {
             return ResponseEntity.status(403).build();
        }

        List<Issue> issues = issueRepository.findByScanId(scanId);
        return ResponseEntity.ok(issueMapper.toDtoList(issues));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IssueResponse> getIssue(
            @PathVariable UUID id,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User springUser
    ) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", id.toString()));

        // Security check
        if (!issue.getScan().getProject().getUser().getEmail().equals(springUser.getUsername())) {
             return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(issueMapper.toDto(issue));
    }
}
