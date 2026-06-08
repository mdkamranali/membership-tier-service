package com.firstclub.membership.service;

import com.firstclub.membership.dto.request.CancelSubscriptionRequest;
import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {

    /** Subscribe a user to a plan + tier. Fails if active subscription exists. */
    SubscriptionResponse subscribe(SubscribeRequest request);

    /** Upgrade or downgrade the tier on an existing active subscription. */
    SubscriptionResponse changeTier(Long subscriptionId, ChangeTierRequest request);

    /** Cancel an active subscription immediately. */
    SubscriptionResponse cancel(Long subscriptionId, CancelSubscriptionRequest request);

    /** Fetch the currently active subscription for a user. */
    SubscriptionResponse getActiveSubscription(Long userId);

    /** Full subscription history for a user. */
    List<SubscriptionResponse> getSubscriptionHistory(Long userId);

    /** Called by the scheduler to expire stale subscriptions. */
    void expireStaleSubscriptions();
}
