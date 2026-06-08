package com.firstclub.membership.dto.request;

import com.firstclub.membership.enums.PlanType;
import com.firstclub.membership.enums.TierLevel;
import jakarta.validation.constraints.NotNull;

/**
 * Payload for subscribing to a membership plan + tier.
 */
public class SubscribeRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Plan type is required")
    private PlanType planType;

    @NotNull(message = "Tier level is required")
    private TierLevel tierLevel;

    public SubscribeRequest() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public PlanType getPlanType() { return planType; }
    public void setPlanType(PlanType planType) { this.planType = planType; }

    public TierLevel getTierLevel() { return tierLevel; }
    public void setTierLevel(TierLevel tierLevel) { this.tierLevel = tierLevel; }
}
