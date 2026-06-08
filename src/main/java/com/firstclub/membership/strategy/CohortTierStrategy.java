package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Arrays;

/**
 * Grants tier eligibility based on the user's assigned cohort.
 * The eligible cohort list is stored in TierConfig as a comma-separated string,
 * making it fully configurable without code changes.
 *
 * Example: tierConfig.eligibleCohorts = "VIP,CORPORATE"
 */
@Component
public class CohortTierStrategy implements TierEvaluationStrategy {

    @Override
    public boolean isEligible(User user, TierConfig tierConfig) {
        if (!StringUtils.hasText(tierConfig.getEligibleCohorts())) return false;
        if (user.getCohort() == null) return false;

        return Arrays.stream(tierConfig.getEligibleCohorts().split(","))
                .map(String::trim)
                .anyMatch(cohort -> cohort.equalsIgnoreCase(user.getCohort().name()));
    }

    @Override
    public String strategyName() {
        return "COHORT";
    }
}
