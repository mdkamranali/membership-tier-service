package com.firstclub.membership;

import com.firstclub.membership.enums.CohortType;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.request.SimulateOrderRequest;
import com.firstclub.membership.dto.response.UserResponse;
import com.firstclub.membership.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class TierEvaluationEngineTest {

    @Autowired private UserService userService;

    @Test
    @DisplayName("New user with no orders evaluates to SILVER")
    void newUser_isSilver() {
        UserResponse user = createUser("silver@test.com", CohortType.STANDARD);
        assertThat(user.getEvaluatedTier()).isEqualTo(TierLevel.SILVER);
    }

    @Test
    @DisplayName("User with 12 orders evaluates to GOLD (order count criterion)")
    void tenPlusOrders_isGold() {
        UserResponse user = createUser("gold_orders@test.com", CohortType.STANDARD);

        // Place 12 small orders
        for (int i = 0; i < 12; i++) {
            SimulateOrderRequest req = new SimulateOrderRequest();
            req.setUserId(user.getId());
            req.setOrderValue(new BigDecimal("100.00"));
            user = userService.simulateOrder(req);
        }

        assertThat(user.getEvaluatedTier()).isEqualTo(TierLevel.GOLD);
    }

    @Test
    @DisplayName("User with ₹22k monthly spend evaluates to PLATINUM (spend criterion)")
    void highMonthlySpend_isPlatinum() {
        UserResponse user = createUser("plat_spend@test.com", CohortType.STANDARD);

        // One big order pushing spend over ₹20k threshold
        SimulateOrderRequest req = new SimulateOrderRequest();
        req.setUserId(user.getId());
        req.setOrderValue(new BigDecimal("22000.00"));
        user = userService.simulateOrder(req);

        assertThat(user.getEvaluatedTier()).isEqualTo(TierLevel.PLATINUM);
    }

    @Test
    @DisplayName("VIP cohort user auto-qualifies for PLATINUM (cohort criterion)")
    void vipCohort_isPlatinum() {
        UserResponse user = createUser("vip@test.com", CohortType.VIP);
        // No orders needed — cohort alone grants PLATINUM
        assertThat(user.getEvaluatedTier()).isEqualTo(TierLevel.PLATINUM);
    }

    @Test
    @DisplayName("CORPORATE cohort user auto-qualifies for PLATINUM")
    void corporateCohort_isPlatinum() {
        UserResponse user = createUser("corp@test.com", CohortType.CORPORATE);
        assertThat(user.getEvaluatedTier()).isEqualTo(TierLevel.PLATINUM);
    }

    @Test
    @DisplayName("INFLUENCER cohort user qualifies for GOLD")
    void influencerCohort_isGold() {
        UserResponse user = createUser("influencer@test.com", CohortType.INFLUENCER);
        assertThat(user.getEvaluatedTier()).isEqualTo(TierLevel.GOLD);
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private UserResponse createUser(String email, CohortType cohort) {
        CreateUserRequest req = new CreateUserRequest();
        req.setEmail(email);
        req.setName("Test " + cohort);
        req.setCohort(cohort);
        return userService.createUser(req);
    }
}
