package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.entity.User;
import org.springframework.stereotype.Component;

/**
 * Promotes a user when their spend in the current rolling month
 * meets or exceeds the tier's configured threshold.
 */
@Component
public class MonthlySpendTierStrategy implements TierEvaluationStrategy {

    @Override
    public boolean isEligible(User user, TierConfig tierConfig) {
        if (user.getCurrentMonthSpend() == null) return false;
        return user.getCurrentMonthSpend().compareTo(tierConfig.getMinMonthlyOrderValue()) >= 0;
    }

    @Override
    public String strategyName() {
        return "MONTHLY_SPEND";
    }
}
