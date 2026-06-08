package com.firstclub.membership.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Immutable audit trail for every subscription state change.
 * Useful for customer support, analytics, and compliance.
 */
@Entity
@Table(name = "subscription_audit_logs",
       indexes = @Index(name = "idx_audit_subscription", columnList = "subscription_id"))
public class SubscriptionAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long subscriptionId;

    @Column(nullable = false)
    private Long userId;

    /** What changed — e.g. SUBSCRIBED, TIER_UPGRADED, TIER_DOWNGRADED, CANCELLED, EXPIRED */
    @Column(nullable = false, length = 50)
    private String action;

    @Column(length = 200)
    private String fromState;

    @Column(length = 200)
    private String toState;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public SubscriptionAuditLog() {}

    public SubscriptionAuditLog(Long id, Long subscriptionId, Long userId, String action,
                                String fromState, String toState, String notes,
                                LocalDateTime createdAt) {
        this.id = id;
        this.subscriptionId = subscriptionId;
        this.userId = userId;
        this.action = action;
        this.fromState = fromState;
        this.toState = toState;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public Long getSubscriptionId() { return subscriptionId; }
    public Long getUserId() { return userId; }
    public String getAction() { return action; }
    public String getFromState() { return fromState; }
    public String getToState() { return toState; }
    public String getNotes() { return notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private Long subscriptionId;
        private Long userId;
        private String action;
        private String fromState;
        private String toState;
        private String notes;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder subscriptionId(Long subscriptionId) { this.subscriptionId = subscriptionId; return this; }
        public Builder userId(Long userId) { this.userId = userId; return this; }
        public Builder action(String action) { this.action = action; return this; }
        public Builder fromState(String fromState) { this.fromState = fromState; return this; }
        public Builder toState(String toState) { this.toState = toState; return this; }
        public Builder notes(String notes) { this.notes = notes; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public SubscriptionAuditLog build() {
            SubscriptionAuditLog log = new SubscriptionAuditLog();
            log.id = this.id;
            log.subscriptionId = this.subscriptionId;
            log.userId = this.userId;
            log.action = this.action;
            log.fromState = this.fromState;
            log.toState = this.toState;
            log.notes = this.notes;
            log.createdAt = this.createdAt;
            return log;
        }
    }
}
