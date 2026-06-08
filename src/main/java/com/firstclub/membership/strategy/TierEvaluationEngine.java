package com.firstclub.membership.strategy;

import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.repository.TierConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * Orchestrates all registered TierEvaluationStrategy beans to determine
 * the highest tier a user qualifies for.
 *
 * Adding a new criterion = implementing TierEvaluationStrategy + @Component.
 * No changes needed here — this class is closed for modification.
 */
@Component
public class TierEvaluationEngine {

    private static final Logger log = LoggerFactory.getLogger(TierEvaluationEngine.class);

    private final List<TierEvaluationStrategy> strategies;
    private final TierConfigRepository tierConfigRepository;

    public TierEvaluationEngine(List<TierEvaluationStrategy> strategies,
                                TierConfigRepository tierConfigRepository) {
        this.strategies = strategies;
        this.tierConfigRepository = tierConfigRepository;
    }

    /**
     * Returns the highest TierLevel this user is eligible for.
     * Falls back to SILVER (lowest tier) if no criteria match.
     *
     * Evaluation order: PLATINUM → GOLD → SILVER.
     * We short-circuit as soon as a tier is matched.
     */
    public TierLevel evaluateTier(User user) {
        // Evaluate tiers from highest to lowest
        List<TierLevel> tiersDescending = Arrays.stream(TierLevel.values())
                .sorted(Comparator.comparingInt(TierLevel::ordinal).reversed())
                .toList();

        for (TierLevel tierLevel : tiersDescending) {
            TierConfig config = tierConfigRepository.findByTierLevel(tierLevel).orElse(null);
            if (config == null) continue;

            boolean eligible = strategies.stream().anyMatch(strategy -> {
                boolean result = strategy.isEligible(user, config);
                if (result) {
                    log.debug("User {} qualified for tier {} via strategy {}",
                            user.getId(), tierLevel, strategy.strategyName());
                }
                return result;
            });

            if (eligible) return tierLevel;
        }

        // Default: lowest tier
        return TierLevel.SILVER;
    }
}
