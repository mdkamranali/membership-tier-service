package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.CohortType;
import com.firstclub.membership.enums.TierLevel;

import java.math.BigDecimal;

public class UserResponse {
    private Long id;
    private String email;
    private String name;
    private CohortType cohort;
    private int totalOrderCount;
    private BigDecimal currentMonthSpend;
    private TierLevel evaluatedTier;

    public UserResponse() {}

    private UserResponse(Builder builder) {
        this.id = builder.id;
        this.email = builder.email;
        this.name = builder.name;
        this.cohort = builder.cohort;
        this.totalOrderCount = builder.totalOrderCount;
        this.currentMonthSpend = builder.currentMonthSpend;
        this.evaluatedTier = builder.evaluatedTier;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public CohortType getCohort() { return cohort; }
    public int getTotalOrderCount() { return totalOrderCount; }
    public BigDecimal getCurrentMonthSpend() { return currentMonthSpend; }
    public TierLevel getEvaluatedTier() { return evaluatedTier; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setName(String name) { this.name = name; }
    public void setCohort(CohortType cohort) { this.cohort = cohort; }
    public void setTotalOrderCount(int totalOrderCount) { this.totalOrderCount = totalOrderCount; }
    public void setCurrentMonthSpend(BigDecimal currentMonthSpend) { this.currentMonthSpend = currentMonthSpend; }
    public void setEvaluatedTier(TierLevel evaluatedTier) { this.evaluatedTier = evaluatedTier; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String email;
        private String name;
        private CohortType cohort;
        private int totalOrderCount;
        private BigDecimal currentMonthSpend;
        private TierLevel evaluatedTier;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder cohort(CohortType cohort) { this.cohort = cohort; return this; }
        public Builder totalOrderCount(int totalOrderCount) { this.totalOrderCount = totalOrderCount; return this; }
        public Builder currentMonthSpend(BigDecimal currentMonthSpend) { this.currentMonthSpend = currentMonthSpend; return this; }
        public Builder evaluatedTier(TierLevel evaluatedTier) { this.evaluatedTier = evaluatedTier; return this; }

        public UserResponse build() { return new UserResponse(this); }
    }
}
