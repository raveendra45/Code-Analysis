package com.inspector.domain.model;

import com.inspector.domain.enums.SourceType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents an uploaded Spring Boot project (via ZIP or GitHub URL).
 *
 * <p>A Project may belong to an individual user, or to a Team (nullable team_id).
 * spring_boot_version and java_version are extracted during the validation step.
 */
@Entity
@Table(
    name = "projects",
    indexes = {
        @Index(name = "idx_projects_user_id",  columnList = "user_id"),
        @Index(name = "idx_projects_team_id",  columnList = "team_id"),
        @Index(name = "idx_projects_created",  columnList = "created_at")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"user", "team", "scans"})
public class Project {

    @Id
    @GeneratedValue
    @UuidGenerator
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @EqualsAndHashCode.Include
    @Column(updatable = false, nullable = false, length = 36)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Nullable — only set when the project belongs to a Team workspace. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(nullable = false, length = 255)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false, length = 20)
    private SourceType sourceType;

    /** GitHub repository URL — set when sourceType = GITHUB. */
    @Column(name = "source_url", length = 512)
    private String sourceUrl;

    /** S3 object key for the uploaded ZIP — set when sourceType = ZIP. */
    @Column(name = "s3_key", length = 512)
    private String s3Key;

    /** Extracted from pom.xml / build.gradle during validation. */
    @Column(name = "spring_boot_version", length = 20)
    private String springBootVersion;

    /** Java source/target version extracted from pom.xml. */
    @Column(name = "java_version", length = 10)
    private String javaVersion;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    @OrderBy("createdAt DESC")
    private List<Scan> scans = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
