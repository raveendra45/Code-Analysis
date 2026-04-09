package com.inspector.domain.model;

import com.inspector.domain.enums.ScanStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a single analysis run against a Project.
 *
 * <p>
 * overall_score is computed by the AnalysisOrchestrator:
 * 
 * <pre>
 *   base = 100
 *   - (criticalIssues * 20) - (highIssues * 10) - (mediumIssues * 5) - (lowIssues * 2)
 *   clamped to [0, 100]
 * </pre>
 *
 * Status transitions: QUEUED → RUNNING → COMPLETED | FAILED
 */
@Entity
@Table(name = "scans", indexes = {
        @Index(name = "idx_scans_project_id", columnList = "project_id"),
        @Index(name = "idx_scans_status", columnList = "status"),
        @Index(name = "idx_scans_created", columnList = "created_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = { "project", "triggeredBy", "results", "issues", "report" })
public class Scan {

    @Id
    @GeneratedValue
    @UuidGenerator
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @EqualsAndHashCode.Include
    @Column(updatable = false, nullable = false, length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    /** The user (or team member) who triggered this scan. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "triggered_by", nullable = false)
    private User triggeredBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ScanStatus status = ScanStatus.QUEUED;

    @Column(name = "total_files_analyzed")
    @Builder.Default
    private int totalFilesAnalyzed = 0;

    @Column(name = "total_issues")
    @Builder.Default
    private int totalIssues = 0;

    @Column(name = "critical_issues")
    @Builder.Default
    private int criticalIssues = 0;

    @Column(name = "high_issues")
    @Builder.Default
    private int highIssues = 0;

    @Column(name = "medium_issues")
    @Builder.Default
    private int mediumIssues = 0;

    @Column(name = "low_issues")
    @Builder.Default
    private int lowIssues = 0;

    /** Score 0–100. Computed after analysis completes. Null while running. */
    @Column(name = "overall_score")
    private Integer overallScore;

    /** Populated only when status = FAILED. */
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "scan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ScanResult> results = new ArrayList<>();

    @OneToMany(mappedBy = "scan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<Issue> issues = new ArrayList<>();

    @OneToOne(mappedBy = "scan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Report report;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    /**
     * Compute and set the overall score based on issue severity counts. Clamped to
     * [0, 100].
     */
    public void computeScore() {
        int deduction = (criticalIssues * 20) + (highIssues * 10) + (mediumIssues * 5) + (lowIssues * 2);
        this.overallScore = Math.max(0, 100 - deduction);
    }
}
