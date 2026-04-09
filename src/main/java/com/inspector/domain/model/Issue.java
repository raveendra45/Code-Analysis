package com.inspector.domain.model;

import com.inspector.domain.enums.IssueCategory;
import com.inspector.domain.enums.IssueSeverity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * A single code issue found by the rule engine during a scan.
 *
 * <p>rule_id follows the format: SB-{CAT}-{NNN}
 * <ul>
 *   <li>SB-SEC-001 = Hardcoded Secret</li>
 *   <li>SB-PER-001 = N+1 Query detected</li>
 *   <li>SB-QUA-001 = Missing @Transactional</li>
 *   <li>SB-BP-001  = Missing @RestControllerAdvice</li>
 * </ul>
 */
@Entity
@Table(
    name = "issues",
    indexes = {
        @Index(name = "idx_issues_scan_id",  columnList = "scan_id"),
        @Index(name = "idx_issues_severity", columnList = "severity"),
        @Index(name = "idx_issues_category", columnList = "category")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "scan")
public class Issue {

    @Id
    @GeneratedValue
    @UuidGenerator
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @EqualsAndHashCode.Include
    @Column(updatable = false, nullable = false, length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scan_id", nullable = false)
    private Scan scan;

    /** Rule identifier, e.g. SB-SEC-001 */
    @Column(name = "rule_id", nullable = false, length = 20)
    private String ruleId;

    @Column(name = "rule_name", nullable = false, length = 255)
    private String ruleName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IssueCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssueSeverity severity;

    /** Relative path inside the project, e.g. src/main/java/com/example/UserService.java */
    @Column(name = "file_path", nullable = false, length = 512)
    private String filePath;

    @Column(name = "line_number")
    private Integer lineNumber;

    @Column(name = "column_number")
    private Integer columnNumber;

    /** The actual offending code snippet (max 1000 chars). */
    @Column(name = "code_snippet", length = 1000)
    private String codeSnippet;

    /** Human-readable description of the problem. */
    @Column(nullable = false, length = 2000)
    private String description;

    /** Actionable fix recommendation shown in the report. */
    @Column(nullable = false, length = 2000)
    private String recommendation;

    /** Link to Spring Boot / OWASP / internal docs for this rule. */
    @Column(name = "documentation_url", length = 512)
    private String documentationUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
