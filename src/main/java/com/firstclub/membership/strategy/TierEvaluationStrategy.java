package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.entity.User;

/**
 * Strategy interface for evaluating whether a user qualifies for a given tier.
 *
 * Implementing a new criterion is as simple as:
 *   1. Create a class that implements this interface.
 *   2. Register it as a Spring bean.
 *   3. The TierEvaluationEngine will pick it up automatically.
 *
 * This keeps tier logic open for extension and closed for modification (OCP).
 */
public interface TierEvaluationStrategy {

    /**
     * Returns true if this strategy determines the user is eligible for the tier.
     *
     * @param user       the user being evaluated
     * @param tierConfig the tier configuration to evaluate against
     */
    boolean isEligible(User user, TierConfig tierConfig);

    /**
     * Human-readable name used in logs and audit entries.
     */
    String strategyName();
}
