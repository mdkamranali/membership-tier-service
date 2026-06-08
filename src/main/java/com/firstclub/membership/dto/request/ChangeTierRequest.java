package com.firstclub.membership.dto.request;

import com.firstclub.membership.enums.TierLevel;
import jakarta.validation.constraints.NotNull;

/**
 * Payload for upgrading or downgrading the tier on an existing subscription.
 */
public class ChangeTierRequest {

    @NotNull(message = "New tier level is required")
    private TierLevel newTierLevel;

    public ChangeTierRequest() {}

    public TierLevel getNewTierLevel() { return newTierLevel; }
    public void setNewTierLevel(TierLevel newTierLevel) { this.newTierLevel = newTierLevel; }
}
