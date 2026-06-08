package com.firstclub.membership.entity;

import com.firstclub.membership.enums.TierLevel;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fully configurable tier definition.
 * All benefits and eligibility thresholds are stored here — no hardcoding.
 *
 * Tier eligibility criteria (any one met promotes the user):
 *  - minOrderCount  : total orders placed >= threshold
 *  - minOrderValue  : total spend in current month >= threshold
 *  - cohortEligible : user's cohort label grants automatic access
 */
@Entity
@Table(name = "tier_configs")
public class TierConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private TierLevel tierLevel;

    @Column(nullable = false, length = 50)
    private String displayName;

    // ── Benefits ────────────────────────────────────────────────────────────
    /** Extra discount percentage applied on selected items. */
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    /** Whether free delivery is included. */
    @Column(nullable = false)
    private boolean freeDelivery;

    /** Whether the member gets access to exclusive deals. */
    @Column(nullable = false)
    private boolean exclusiveDeals;

    /** Whether the member gets early access to sales. */
    @Column(nullable = false)
    private boolean earlyAccessSales;

    /** Whether the member gets priority customer support. */
    @Column(nullable = false)
    private boolean prioritySupport;

    /** Exclusive coupon code (nullable – not all tiers have one). */
    @Column(length = 50)
    private String exclusiveCouponCode;

    // ── Eligibility Criteria ─────────────────────────────────────────────────
    /** Minimum cumulative order count to reach this tier automatically. */
    @Column(nullable = false)
    private int minOrderCount;

    /** Minimum total spend in a rolling month window to reach this tier. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal minMonthlyOrderValue;

    /** Comma-separated cohort types that are auto-eligible for this tier. */
    @Column(length = 255)
    private String eligibleCohorts;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public TierConfig() {}

    public TierConfig(Long id, TierLevel tierLevel, String displayName,
                      BigDecimal discountPercent, boolean freeDelivery, boolean exclusiveDeals,
                      boolean earlyAccessSales, boolean prioritySupport, String exclusiveCouponCode,
                      int minOrderCount, BigDecimal minMonthlyOrderValue, String eligibleCohorts,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.tierLevel = tierLevel;
        this.displayName = displayName;
        this.discountPercent = discountPercent;
        this.freeDelivery = freeDelivery;
        this.exclusiveDeals = exclusiveDeals;
        this.earlyAccessSales = earlyAccessSales;
        this.prioritySupport = prioritySupport;
        this.exclusiveCouponCode = exclusiveCouponCode;
        this.minOrderCount = minOrderCount;
        this.minMonthlyOrderValue = minMonthlyOrderValue;
        this.eligibleCohorts = eligibleCohorts;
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

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public TierLevel getTierLevel() { return tierLevel; }
    public String getDisplayName() { return displayName; }
    public BigDecimal getDiscountPercent() { return discountPercent; }
    public boolean isFreeDelivery() { return freeDelivery; }
    public boolean isExclusiveDeals() { return exclusiveDeals; }
    public boolean isEarlyAccessSales() { return earlyAccessSales; }
    public boolean isPrioritySupport() { return prioritySupport; }
    public String getExclusiveCouponCode() { return exclusiveCouponCode; }
    public int getMinOrderCount() { return minOrderCount; }
    public BigDecimal getMinMonthlyOrderValue() { return minMonthlyOrderValue; }
    public String getEligibleCohorts() { return eligibleCohorts; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id) { this.id = id; }
    public void setTierLevel(TierLevel tierLevel) { this.tierLevel = tierLevel; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }
    public void setFreeDelivery(boolean freeDelivery) { this.freeDelivery = freeDelivery; }
    public void setExclusiveDeals(boolean exclusiveDeals) { this.exclusiveDeals = exclusiveDeals; }
    public void setEarlyAccessSales(boolean earlyAccessSales) { this.earlyAccessSales = earlyAccessSales; }
    public void setPrioritySupport(boolean prioritySupport) { this.prioritySupport = prioritySupport; }
    public void setExclusiveCouponCode(String exclusiveCouponCode) { this.exclusiveCouponCode = exclusiveCouponCode; }
    public void setMinOrderCount(int minOrderCount) { this.minOrderCount = minOrderCount; }
    public void setMinMonthlyOrderValue(BigDecimal minMonthlyOrderValue) { this.minMonthlyOrderValue = minMonthlyOrderValue; }
    public void setEligibleCohorts(String eligibleCohorts) { this.eligibleCohorts = eligibleCohorts; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private TierLevel tierLevel;
        private String displayName;
        private BigDecimal discountPercent;
        private boolean freeDelivery;
        private boolean exclusiveDeals;
        private boolean earlyAccessSales;
        private boolean prioritySupport;
        private String exclusiveCouponCode;
        private int minOrderCount;
        private BigDecimal minMonthlyOrderValue;
        private String eligibleCohorts;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder tierLevel(TierLevel tierLevel) { this.tierLevel = tierLevel; return this; }
        public Builder displayName(String displayName) { this.displayName = displayName; return this; }
        public Builder discountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; return this; }
        public Builder freeDelivery(boolean freeDelivery) { this.freeDelivery = freeDelivery; return this; }
        public Builder exclusiveDeals(boolean exclusiveDeals) { this.exclusiveDeals = exclusiveDeals; return this; }
        public Builder earlyAccessSales(boolean earlyAccessSales) { this.earlyAccessSales = earlyAccessSales; return this; }
        public Builder prioritySupport(boolean prioritySupport) { this.prioritySupport = prioritySupport; return this; }
        public Builder exclusiveCouponCode(String exclusiveCouponCode) { this.exclusiveCouponCode = exclusiveCouponCode; return this; }
        public Builder minOrderCount(int minOrderCount) { this.minOrderCount = minOrderCount; return this; }
        public Builder minMonthlyOrderValue(BigDecimal minMonthlyOrderValue) { this.minMonthlyOrderValue = minMonthlyOrderValue; return this; }
        public Builder eligibleCohorts(String eligibleCohorts) { this.eligibleCohorts = eligibleCohorts; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public TierConfig build() {
            TierConfig t = new TierConfig();
            t.id = this.id;
            t.tierLevel = this.tierLevel;
            t.displayName = this.displayName;
            t.discountPercent = this.discountPercent;
            t.freeDelivery = this.freeDelivery;
            t.exclusiveDeals = this.exclusiveDeals;
            t.earlyAccessSales = this.earlyAccessSales;
            t.prioritySupport = this.prioritySupport;
            t.exclusiveCouponCode = this.exclusiveCouponCode;
            t.minOrderCount = this.minOrderCount;
            t.minMonthlyOrderValue = this.minMonthlyOrderValue;
            t.eligibleCohorts = this.eligibleCohorts;
            t.createdAt = this.createdAt;
            t.updatedAt = this.updatedAt;
            return t;
        }
    }
}
