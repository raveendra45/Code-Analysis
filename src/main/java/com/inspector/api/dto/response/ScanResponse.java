package com.inspector.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScanResponse {
    private UUID id;
    private String status;
    private String errorMessage;
    private Integer overallScore;
    private Instant startedAt;
    private Instant completedAt;
    private int totalIssues;
    private int processedFiles;
    private int criticalIssues;
    private int highIssues;
    private int mediumIssues;
    private int lowIssues;
}
