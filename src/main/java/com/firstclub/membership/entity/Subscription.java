package com.firstclub.membership.entity;

import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierLevel;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Represents a user's active (or historical) membership subscription.
 *
 * Concurrency safety:
 *   @Version provides optimistic locking — concurrent upgrade/downgrade
 *   requests on the same subscription will trigger an
 *   OptimisticLockException rather than silently overwriting each other.
 */
@Entity
@Table(name = "subscriptions",
       indexes = {
           @Index(name = "idx_subscription_user", columnList = "user_id"),
           @Index(name = "idx_subscription_status", columnList = "status")
       })
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Optimistic locking — prevents lost-update on concurrent tier changes. */
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private MembershipPlan plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TierLevel tierLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionStatus status;

    @Column(nullable = false)
    private LocalDateTime startDate;

    @Column(nullable = false)
    private LocalDateTime endDate;

    /** Timestamp of last tier change (upgrade or downgrade). */
    private LocalDateTime tierChangedAt;

    /** Timestamp of cancellation, if applicable. */
    private LocalDateTime cancelledAt;

    /** Reason provided on cancellation. */
    @Column(length = 500)
    private String cancellationReason;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public Subscription() {}

    public Subscription(Long id, Long version, User user, MembershipPlan plan,
                        TierLevel tierLevel, SubscriptionStatus status,
                        LocalDateTime startDate, LocalDateTime endDate,
                        LocalDateTime tierChangedAt, LocalDateTime cancelledAt,
                        String cancellationReason, LocalDateTime createdAt,
                        LocalDateTime updatedAt) {
        this.id = id;
        this.version = version;
        this.user = user;
        this.plan = plan;
        this.tierLevel = tierLevel;
        this.status = status;
        this.startDate = startDate;
        this.endDate = endDate;
        this.tierChangedAt = tierChangedAt;
        this.cancelledAt = cancelledAt;
        this.cancellationReason = cancellationReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return status == SubscriptionStatus.ACTIVE && endDate.isAfter(LocalDateTime.now());
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public Long getVersion() { return version; }
    public User getUser() { return user; }
    public MembershipPlan getPlan() { return plan; }
    public TierLevel getTierLevel() { return tierLevel; }
    public SubscriptionStatus getStatus() { return status; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public LocalDateTime getTierChangedAt() { return tierChangedAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public String getCancellationReason() { return cancellationReason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id) { this.id = id; }
    public void setVersion(Long version) { this.version = version; }
    public void setUser(User user) { this.user = user; }
    public void setPlan(MembershipPlan plan) { this.plan = plan; }
    public void setTierLevel(TierLevel tierLevel) { this.tierLevel = tierLevel; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    public void setTierChangedAt(LocalDateTime tierChangedAt) { this.tierChangedAt = tierChangedAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private Long version;
        private User user;
        private MembershipPlan plan;
        private TierLevel tierLevel;
        private SubscriptionStatus status;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private LocalDateTime tierChangedAt;
        private LocalDateTime cancelledAt;
        private String cancellationReason;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder version(Long version) { this.version = version; return this; }
        public Builder user(User user) { this.user = user; return this; }
        public Builder plan(MembershipPlan plan) { this.plan = plan; return this; }
        public Builder tierLevel(TierLevel tierLevel) { this.tierLevel = tierLevel; return this; }
        public Builder status(SubscriptionStatus status) { this.status = status; return this; }
        public Builder startDate(LocalDateTime startDate) { this.startDate = startDate; return this; }
        public Builder endDate(LocalDateTime endDate) { this.endDate = endDate; return this; }
        public Builder tierChangedAt(LocalDateTime tierChangedAt) { this.tierChangedAt = tierChangedAt; return this; }
        public Builder cancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; return this; }
        public Builder cancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Subscription build() {
            Subscription s = new Subscription();
            s.id = this.id;
            s.version = this.version;
            s.user = this.user;
            s.plan = this.plan;
            s.tierLevel = this.tierLevel;
            s.status = this.status;
            s.startDate = this.startDate;
            s.endDate = this.endDate;
            s.tierChangedAt = this.tierChangedAt;
            s.cancelledAt = this.cancelledAt;
            s.cancellationReason = this.cancellationReason;
            s.createdAt = this.createdAt;
            s.updatedAt = this.updatedAt;
            return s;
        }
    }
}
