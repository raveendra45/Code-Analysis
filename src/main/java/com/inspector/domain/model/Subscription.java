package com.inspector.domain.model;

import com.inspector.domain.enums.SubscriptionPlan;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

/**
 * Tracks a user's subscription tier and scan usage.
 *
 * <p>scans_used_this_month is reset via a @Scheduled job on the 1st of each month.
 * stripe_customer_id and stripe_subscription_id are set after Stripe checkout.
 */
@Entity
@Table(
    name = "subscriptions",
    indexes = {
        @Index(name = "idx_subscriptions_user_id", columnList = "user_id"),
        @Index(name = "idx_subscriptions_stripe_customer", columnList = "stripe_customer_id")
    }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "user")
public class Subscription {

    @Id
    @GeneratedValue
    @UuidGenerator
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR)
    @EqualsAndHashCode.Include
    @Column(updatable = false, nullable = false, length = 36)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SubscriptionPlan plan = SubscriptionPlan.FREE;

    @Column(name = "stripe_customer_id", unique = true, length = 255)
    private String stripeCustomerId;

    @Column(name = "stripe_subscription_id", unique = true, length = 255)
    private String stripeSubscriptionId;

    /**
     * Subscription lifecycle status — mirrors Stripe's subscription status values.
     * Possible: ACTIVE, CANCELED, PAST_DUE, TRIALING, UNPAID
     */
    @Column(nullable = false, length = 30)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "scans_used_this_month", nullable = false)
    @Builder.Default
    private int scansUsedThisMonth = 0;

    /**
     * -1 means unlimited (PRO / TEAM plans).
     * FREE plan default: 1 scan/month.
     */
    @Column(name = "scans_limit", nullable = false)
    @Builder.Default
    private int scansLimit = 1;

    @Column(name = "current_period_start")
    private Instant currentPeriodStart;

    @Column(name = "current_period_end")
    private Instant currentPeriodEnd;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    /** Returns true if the user may run another scan under their current plan. */
    public boolean canScan() {
        if (scansLimit == -1) return true;           // unlimited
        return scansUsedThisMonth < scansLimit;
    }

    public void incrementScanCount() {
        this.scansUsedThisMonth++;
    }

    public void resetMonthlyUsage() {
        this.scansUsedThisMonth = 0;
    }
}
