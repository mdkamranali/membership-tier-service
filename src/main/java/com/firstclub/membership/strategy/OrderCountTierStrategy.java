package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.entity.User;
import org.springframework.stereotype.Component;

/**
 * Promotes a user when their total lifetime order count meets the tier threshold.
 */
@Component
public class OrderCountTierStrategy implements TierEvaluationStrategy {

    @Override
    public boolean isEligible(User user, TierConfig tierConfig) {
        return user.getTotalOrderCount() >= tierConfig.getMinOrderCount();
    }

    @Override
    public String strategyName() {
        return "ORDER_COUNT";
    }
}
