package com.firstclub.membership.scheduler;

import com.firstclub.membership.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduled job that runs every 5 minutes to mark expired subscriptions.
 *
 * In production this could be driven by a distributed scheduler (Quartz, ShedLock)
 * to avoid multiple pod conflicts in a clustered environment.
 */
@Component
public class SubscriptionExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionExpiryScheduler.class);

    private final SubscriptionService subscriptionService;

    public SubscriptionExpiryScheduler(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    /**
     * Runs every 5 minutes.
     * fixedDelay ensures the next run only starts after the current one completes,
     * preventing overlapping executions.
     */
    @Scheduled(fixedDelay = 5 * 60 * 1000)
    public void expireSubscriptions() {
        log.debug("Running subscription expiry check...");
        subscriptionService.expireStaleSubscriptions();
    }
}
