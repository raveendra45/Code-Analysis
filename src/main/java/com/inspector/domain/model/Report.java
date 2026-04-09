package com.inspector.domain.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * Stores generated report metadata.  Actual file lives on S3.
 *
 * <p>download_url is a presigned S3 URL — regenerated on-demand via ReportController.
 * expires_at tracks the presigned URL TTL (not the report itself).
 */
@Entity
@Table(
    name = "reports",
    indexes = {
        @Index(name = "idx_reports_scan_id", columnList = "scan_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "scan")
public class Report {

    @Id
    @GeneratedValue
    @UuidGenerator
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @EqualsAndHashCode.Include
    @Column(updatable = false, nullable = false, length = 36)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "scan_id", nullable = false, unique = true)
    private Scan scan;

    /** PDF or JSON */
    @Column(nullable = false, length = 10)
    @Builder.Default
    private String format = "PDF";

    /** S3 object key for the generated report file. */
    @Column(name = "s3_key", nullable = false, length = 512)
    private String s3Key;

    /** Presigned URL — regenerated on each download request. */
    @Column(name = "download_url", length = 2048)
    private String downloadUrl;

    /** When the current presigned URL expires. */
    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "generated_at", nullable = false, updatable = false)
    private Instant generatedAt;

    @PrePersist
    protected void onCreate() {
        generatedAt = Instant.now();
    }

    /** Returns true if the current presigned URL is still valid. */
    public boolean isUrlValid() {
        return expiresAt != null && Instant.now().isBefore(expiresAt);
    }
}
