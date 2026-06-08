package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.PlanType;

import java.math.BigDecimal;

public class MembershipPlanResponse {
    private Long id;
    private PlanType planType;
    private String name;
    private String description;
    private BigDecimal price;
    private int durationDays;
    private boolean active;

    public MembershipPlanResponse() {}

    private MembershipPlanResponse(Builder builder) {
        this.id = builder.id;
        this.planType = builder.planType;
        this.name = builder.name;
        this.description = builder.description;
        this.price = builder.price;
        this.durationDays = builder.durationDays;
        this.active = builder.active;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public PlanType getPlanType() { return planType; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getDurationDays() { return durationDays; }
    public boolean isActive() { return active; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id) { this.id = id; }
    public void setPlanType(PlanType planType) { this.planType = planType; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
    public void setActive(boolean active) { this.active = active; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private PlanType planType;
        private String name;
        private String description;
        private BigDecimal price;
        private int durationDays;
        private boolean active;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder planType(PlanType planType) { this.planType = planType; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder price(BigDecimal price) { this.price = price; return this; }
        public Builder durationDays(int durationDays) { this.durationDays = durationDays; return this; }
        public Builder active(boolean active) { this.active = active; return this; }

        public MembershipPlanResponse build() { return new MembershipPlanResponse(this); }
    }
}
