package com.firstclub.membership;

import com.firstclub.membership.dto.request.CancelSubscriptionRequest;
import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.enums.CohortType;
import com.firstclub.membership.enums.PlanType;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.exception.BusinessException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.response.UserResponse;
import com.firstclub.membership.service.SubscriptionService;
import com.firstclub.membership.service.UserService;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class SubscriptionServiceTest {

    @Autowired private SubscriptionService subscriptionService;
    @Autowired private UserService userService;

    private Long userId;

    @BeforeEach
    void setUp() {
        CreateUserRequest req = new CreateUserRequest();
        req.setEmail("test+" + System.nanoTime() + "@demo.com");
        req.setName("Test User");
        req.setCohort(CohortType.STANDARD);
        userId = userService.createUser(req).getId();
    }

    @Test
    @DisplayName("User can subscribe to a plan successfully")
    void subscribe_success() {
        SubscribeRequest req = buildSubscribeRequest(PlanType.MONTHLY, TierLevel.SILVER);
        SubscriptionResponse response = subscriptionService.subscribe(req);

        assertThat(response.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(response.getTierLevel()).isEqualTo(TierLevel.SILVER);
        assertThat(response.isActive()).isTrue();
        assertThat(response.getDaysRemaining()).isGreaterThan(0);
    }

    @Test
    @DisplayName("Duplicate subscription throws BusinessException")
    void subscribe_duplicateThrows() {
        subscriptionService.subscribe(buildSubscribeRequest(PlanType.MONTHLY, TierLevel.SILVER));

        assertThatThrownBy(() ->
                subscriptionService.subscribe(buildSubscribeRequest(PlanType.QUARTERLY, TierLevel.GOLD))
        ).isInstanceOf(BusinessException.class)
         .hasMessageContaining("already has an active subscription");
    }

    @Test
    @DisplayName("Tier upgrade works correctly")
    void changeTier_upgrade() {
        SubscriptionResponse sub = subscriptionService.subscribe(
                buildSubscribeRequest(PlanType.MONTHLY, TierLevel.SILVER));

        ChangeTierRequest req = new ChangeTierRequest();
        req.setNewTierLevel(TierLevel.GOLD);
        SubscriptionResponse updated = subscriptionService.changeTier(sub.getId(), req);

        assertThat(updated.getTierLevel()).isEqualTo(TierLevel.GOLD);
        assertThat(updated.getTierChangedAt()).isNotNull();
    }

    @Test
    @DisplayName("Tier downgrade works correctly")
    void changeTier_downgrade() {
        SubscriptionResponse sub = subscriptionService.subscribe(
                buildSubscribeRequest(PlanType.YEARLY, TierLevel.PLATINUM));

        ChangeTierRequest req = new ChangeTierRequest();
        req.setNewTierLevel(TierLevel.SILVER);
        SubscriptionResponse updated = subscriptionService.changeTier(sub.getId(), req);

        assertThat(updated.getTierLevel()).isEqualTo(TierLevel.SILVER);
    }

    @Test
    @DisplayName("Changing to same tier throws BusinessException")
    void changeTier_sameTierThrows() {
        SubscriptionResponse sub = subscriptionService.subscribe(
                buildSubscribeRequest(PlanType.MONTHLY, TierLevel.GOLD));

        ChangeTierRequest req = new ChangeTierRequest();
        req.setNewTierLevel(TierLevel.GOLD);

        assertThatThrownBy(() -> subscriptionService.changeTier(sub.getId(), req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already on tier");
    }

    @Test
    @DisplayName("Cancel subscription successfully")
    void cancel_success() {
        SubscriptionResponse sub = subscriptionService.subscribe(
                buildSubscribeRequest(PlanType.MONTHLY, TierLevel.SILVER));

        CancelSubscriptionRequest cancelReq = new CancelSubscriptionRequest();
        cancelReq.setReason("No longer needed");
        SubscriptionResponse cancelled = subscriptionService.cancel(sub.getId(), cancelReq);

        assertThat(cancelled.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        assertThat(cancelled.isActive()).isFalse();
    }

    @Test
    @DisplayName("Cannot cancel already cancelled subscription")
    void cancel_alreadyCancelledThrows() {
        SubscriptionResponse sub = subscriptionService.subscribe(
                buildSubscribeRequest(PlanType.MONTHLY, TierLevel.SILVER));
        subscriptionService.cancel(sub.getId(), null);

        assertThatThrownBy(() -> subscriptionService.cancel(sub.getId(), null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("not active");
    }

    @Test
    @DisplayName("Get active subscription returns correct data")
    void getActiveSubscription() {
        subscriptionService.subscribe(buildSubscribeRequest(PlanType.QUARTERLY, TierLevel.GOLD));
        SubscriptionResponse active = subscriptionService.getActiveSubscription(userId);

        assertThat(active).isNotNull();
        assertThat(active.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(active.getTierBenefits()).isNotNull();
        assertThat(active.getTierBenefits().isFreeDelivery()).isTrue(); // GOLD has free delivery
    }

    @Test
    @DisplayName("No active subscription throws ResourceNotFoundException")
    void getActiveSubscription_notFoundThrows() {
        assertThatThrownBy(() -> subscriptionService.getActiveSubscription(userId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Subscription history returns all entries")
    void getSubscriptionHistory() {
        SubscriptionResponse sub = subscriptionService.subscribe(
                buildSubscribeRequest(PlanType.MONTHLY, TierLevel.SILVER));
        subscriptionService.cancel(sub.getId(), null);

        assertThat(subscriptionService.getSubscriptionHistory(userId)).hasSize(1);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private SubscribeRequest buildSubscribeRequest(PlanType planType, TierLevel tier) {
        SubscribeRequest req = new SubscribeRequest();
        req.setUserId(userId);
        req.setPlanType(planType);
        req.setTierLevel(tier);
        return req;
    }
}
