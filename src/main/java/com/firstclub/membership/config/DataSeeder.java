package com.firstclub.membership.config;

import com.firstclub.membership.entity.MembershipPlan;
import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.enums.CohortType;
import com.firstclub.membership.enums.PlanType;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.TierConfigRepository;
import com.firstclub.membership.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Seeds the database with default plans, tiers, and demo users on startup.
 * Only seeds if the tables are empty (idempotent).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final MembershipPlanRepository planRepository;
    private final TierConfigRepository tierConfigRepository;
    private final UserRepository userRepository;

    public DataSeeder(MembershipPlanRepository planRepository,
                      TierConfigRepository tierConfigRepository,
                      UserRepository userRepository) {
        this.planRepository = planRepository;
        this.tierConfigRepository = tierConfigRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        seedPlans();
        seedTiers();
        seedDemoUsers();
        log.info("✅ Data seeding complete.");
    }

    private void seedPlans() {
        if (planRepository.count() > 0) return;

        planRepository.save(MembershipPlan.builder()
                .planType(PlanType.MONTHLY)
                .name("Monthly Plan")
                .description("Flexible monthly subscription. Cancel anytime.")
                .price(new BigDecimal("299.00"))
                .durationDays(30)
                .active(true)
                .build());

        planRepository.save(MembershipPlan.builder()
                .planType(PlanType.QUARTERLY)
                .name("Quarterly Plan")
                .description("3-month subscription. Save 15% vs monthly.")
                .price(new BigDecimal("749.00"))
                .durationDays(90)
                .active(true)
                .build());

        planRepository.save(MembershipPlan.builder()
                .planType(PlanType.YEARLY)
                .name("Yearly Plan")
                .description("Annual subscription. Best value — save 35% vs monthly.")
                .price(new BigDecimal("2399.00"))
                .durationDays(365)
                .active(true)
                .build());

        log.info("Seeded 3 membership plans.");
    }

    private void seedTiers() {
        if (tierConfigRepository.count() > 0) return;

        // SILVER — Entry tier
        tierConfigRepository.save(TierConfig.builder()
                .tierLevel(TierLevel.SILVER)
                .displayName("Silver")
                .discountPercent(new BigDecimal("5.00"))
                .freeDelivery(false)
                .exclusiveDeals(false)
                .earlyAccessSales(false)
                .prioritySupport(false)
                .exclusiveCouponCode(null)
                .minOrderCount(0)                                 // Everyone qualifies
                .minMonthlyOrderValue(new BigDecimal("0.00"))
                .eligibleCohorts("STANDARD,EARLY_ADOPTER")
                .build());

        // GOLD — Mid tier
        tierConfigRepository.save(TierConfig.builder()
                .tierLevel(TierLevel.GOLD)
                .displayName("Gold")
                .discountPercent(new BigDecimal("10.00"))
                .freeDelivery(true)
                .exclusiveDeals(true)
                .earlyAccessSales(false)
                .prioritySupport(false)
                .exclusiveCouponCode("GOLD10")
                .minOrderCount(10)                                // >= 10 lifetime orders
                .minMonthlyOrderValue(new BigDecimal("5000.00")) // OR ₹5k/month spend
                .eligibleCohorts("INFLUENCER")
                .build());

        // PLATINUM — Premium tier
        tierConfigRepository.save(TierConfig.builder()
                .tierLevel(TierLevel.PLATINUM)
                .displayName("Platinum")
                .discountPercent(new BigDecimal("20.00"))
                .freeDelivery(true)
                .exclusiveDeals(true)
                .earlyAccessSales(true)
                .prioritySupport(true)
                .exclusiveCouponCode("PLAT20")
                .minOrderCount(50)                                  // >= 50 lifetime orders
                .minMonthlyOrderValue(new BigDecimal("20000.00"))   // OR ₹20k/month spend
                .eligibleCohorts("VIP,CORPORATE")
                .build());

        log.info("Seeded 3 tier configurations.");
    }

    private void seedDemoUsers() {
        if (userRepository.count() > 0) return;

        // Standard user — will land on SILVER
        userRepository.save(User.builder()
                .email("alice@demo.com")
                .name("Alice (Standard)")
                .cohort(CohortType.STANDARD)
                .totalOrderCount(2)
                .currentMonthSpend(new BigDecimal("800.00"))
                .build());

        // Power user — 12 orders qualifies for GOLD
        userRepository.save(User.builder()
                .email("bob@demo.com")
                .name("Bob (Gold eligible)")
                .cohort(CohortType.STANDARD)
                .totalOrderCount(12)
                .currentMonthSpend(new BigDecimal("3000.00"))
                .build());

        // VIP cohort — auto-qualifies for PLATINUM
        userRepository.save(User.builder()
                .email("carol@demo.com")
                .name("Carol (VIP Cohort)")
                .cohort(CohortType.VIP)
                .totalOrderCount(5)
                .currentMonthSpend(new BigDecimal("1500.00"))
                .build());

        // Heavy spender — ₹22k/month → PLATINUM
        userRepository.save(User.builder()
                .email("dave@demo.com")
                .name("Dave (Platinum by spend)")
                .cohort(CohortType.STANDARD)
                .totalOrderCount(8)
                .currentMonthSpend(new BigDecimal("22000.00"))
                .build());

        log.info("Seeded 4 demo users.");
    }
}
