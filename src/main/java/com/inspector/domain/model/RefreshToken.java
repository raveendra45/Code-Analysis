package com.inspector.domain.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * Persisted refresh token record.
 *
 * <p>Security design:
 * <ul>
 *   <li>Only the BCrypt hash of the token is stored — never the raw token.</li>
 *   <li>Revoked flag allows instant invalidation without waiting for expiry.</li>
 *   <li>ip_address + device_info enable suspicious login detection in future.</li>
 *   <li>Tokens are cleaned up by a @Scheduled job weekly (expired + revoked).</li>
 * </ul>
 */
@Entity
@Table(
    name = "refresh_tokens",
    indexes = {
        @Index(name = "idx_refresh_token_hash",    columnList = "token_hash"),
        @Index(name = "idx_refresh_token_user_id", columnList = "user_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "user")
public class RefreshToken {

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

    /** BCrypt hash of the opaque token string sent to the client. */
    @Column(name = "token_hash", nullable = false, unique = true, length = 512)
    private String tokenHash;

    @Column(name = "device_info", length = 512)
    private String deviceInfo;

    @Column(name = "ip_address", length = 45)  // supports IPv6
    private String ipAddress;

    @Column(nullable = false)
    @Builder.Default
    private boolean revoked = false;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    /** Returns true if this token has expired or been explicitly revoked. */
    public boolean isExpiredOrRevoked() {
        return revoked || Instant.now().isAfter(expiresAt);
    }
}
