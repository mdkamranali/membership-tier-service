package com.firstclub.membership.dto.response;

import com.firstclub.membership.enums.TierLevel;

import java.math.BigDecimal;

public class TierConfigResponse {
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

    public TierConfigResponse() {}

    private TierConfigResponse(Builder builder) {
        this.id = builder.id;
        this.tierLevel = builder.tierLevel;
        this.displayName = builder.displayName;
        this.discountPercent = builder.discountPercent;
        this.freeDelivery = builder.freeDelivery;
        this.exclusiveDeals = builder.exclusiveDeals;
        this.earlyAccessSales = builder.earlyAccessSales;
        this.prioritySupport = builder.prioritySupport;
        this.exclusiveCouponCode = builder.exclusiveCouponCode;
        this.minOrderCount = builder.minOrderCount;
        this.minMonthlyOrderValue = builder.minMonthlyOrderValue;
        this.eligibleCohorts = builder.eligibleCohorts;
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

        public TierConfigResponse build() { return new TierConfigResponse(this); }
    }
}
