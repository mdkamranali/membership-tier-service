package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierLevel;

import java.time.LocalDateTime;

public class SubscriptionResponse {
    private Long id;
    private Long userId;
    private String userName;
    private MembershipPlanResponse plan;
    private TierLevel tierLevel;
    private TierConfigResponse tierBenefits;
    private SubscriptionStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime tierChangedAt;
    private long daysRemaining;
    private boolean active;

    public SubscriptionResponse() {}

    private SubscriptionResponse(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.userName = builder.userName;
        this.plan = builder.plan;
        this.tierLevel = builder.tierLevel;
        this.tierBenefits = builder.tierBenefits;
        this.status = builder.status;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
        this.tierChangedAt = builder.tierChangedAt;
        this.daysRemaining = builder.daysRemaining;
        this.active = builder.active;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUserName() { return userName; }
    public MembershipPlanResponse getPlan() { return plan; }
    public TierLevel getTierLevel() { return tierLevel; }
    public TierConfigResponse getTierBenefits() { return tierBenefits; }
    public SubscriptionStatus getStatus() { return status; }
    public LocalDateTime getStartDate() { return startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public LocalDateTime getTierChangedAt() { return tierChangedAt; }
    public long getDaysRemaining() { return daysRemaining; }
    public boolean isActive() { return active; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setPlan(MembershipPlanResponse plan) { this.plan = plan; }
    public void setTierLevel(TierLevel tierLevel) { this.tierLevel = tierLevel; }
    public void setTierBenefits(TierConfigResponse tierBenefits) { this.tierBenefits = tierBenefits; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    public void setTierChangedAt(LocalDateTime tierChangedAt) { this.tierChangedAt = tierChangedAt; }
    public void setDaysRemaining(long daysRemaining) { this.daysRemaining = daysRemaining; }
    public void setActive(boolean active) { this.active = active; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private Long userId;
        private String userName;
        private MembershipPlanResponse plan;
        private TierLevel tierLevel;
        private TierConfigResponse tierBenefits;
        private SubscriptionStatus status;
        private LocalDateTime startDate;
        private LocalDateTime endDate;
        private LocalDateTime tierChangedAt;
        private long daysRemaining;
        private boolean active;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder userId(Long userId) { this.userId = userId; return this; }
        public Builder userName(String userName) { this.userName = userName; return this; }
        public Builder plan(MembershipPlanResponse plan) { this.plan = plan; return this; }
        public Builder tierLevel(TierLevel tierLevel) { this.tierLevel = tierLevel; return this; }
        public Builder tierBenefits(TierConfigResponse tierBenefits) { this.tierBenefits = tierBenefits; return this; }
        public Builder status(SubscriptionStatus status) { this.status = status; return this; }
        public Builder startDate(LocalDateTime startDate) { this.startDate = startDate; return this; }
        public Builder endDate(LocalDateTime endDate) { this.endDate = endDate; return this; }
        public Builder tierChangedAt(LocalDateTime tierChangedAt) { this.tierChangedAt = tierChangedAt; return this; }
        public Builder daysRemaining(long daysRemaining) { this.daysRemaining = daysRemaining; return this; }
        public Builder active(boolean active) { this.active = active; return this; }

        public SubscriptionResponse build() { return new SubscriptionResponse(this); }
    }
}
