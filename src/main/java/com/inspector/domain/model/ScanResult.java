package com.inspector.domain.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.inspector.domain.enums.IssueCategory;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

/**
 * Category-level aggregate for a scan.  One row per category per scan.
 * metadata (JSONB) holds additional engine-specific data for that category.
 */
@Entity
@Table(
    name = "scan_results",
    indexes = {
        @Index(name = "idx_scan_results_scan_id", columnList = "scan_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "scan")
public class ScanResult {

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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private IssueCategory category;

    /** Score 0–100 for this specific category. */
    @Column(name = "category_score", nullable = false)
    private int categoryScore;

    @Column(name = "issues_count", nullable = false)
    @Builder.Default
    private int issuesCount = 0;

    /** Arbitrary JSON for engine-specific extended results (rule hit counts, etc.). */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metadata", columnDefinition = "json")   // ← Use "json" (not jsonb)
    private JsonNode metadata;
}
