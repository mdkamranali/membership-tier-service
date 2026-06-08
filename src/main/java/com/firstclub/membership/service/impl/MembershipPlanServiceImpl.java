package com.firstclub.membership.service.impl;

import com.firstclub.membership.dto.response.MembershipPlanResponse;
import com.firstclub.membership.dto.response.TierConfigResponse;
import com.firstclub.membership.entity.MembershipPlan;
import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.MembershipPlanRepository;
import com.firstclub.membership.repository.TierConfigRepository;
import com.firstclub.membership.service.MembershipPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MembershipPlanServiceImpl implements MembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final TierConfigRepository tierConfigRepository;

    public MembershipPlanServiceImpl(MembershipPlanRepository planRepository,
                                     TierConfigRepository tierConfigRepository) {
        this.planRepository = planRepository;
        this.tierConfigRepository = tierConfigRepository;
    }

    @Override
    public List<MembershipPlanResponse> getAllActivePlans() {
        return planRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<TierConfigResponse> getAllTiers() {
        return tierConfigRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public MembershipPlanResponse getPlanById(Long planId) {
        return planRepository.findById(planId)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("MembershipPlan", planId));
    }

    @Override
    public TierConfigResponse getTierByLevel(String tierLevel) {
        TierLevel level;
        try {
            level = TierLevel.valueOf(tierLevel.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResourceNotFoundException("TierLevel not found: " + tierLevel);
        }
        return tierConfigRepository.findByTierLevel(level)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("TierConfig for " + tierLevel));
    }

    // ── Mappers ──────────────────────────────────────────────────────────────

    public MembershipPlanResponse toResponse(MembershipPlan plan) {
        return MembershipPlanResponse.builder()
                .id(plan.getId())
                .planType(plan.getPlanType())
                .name(plan.getName())
                .description(plan.getDescription())
                .price(plan.getPrice())
                .durationDays(plan.getDurationDays())
                .active(plan.isActive())
                .build();
    }

    public TierConfigResponse toResponse(TierConfig tier) {
        return TierConfigResponse.builder()
                .id(tier.getId())
                .tierLevel(tier.getTierLevel())
                .displayName(tier.getDisplayName())
                .discountPercent(tier.getDiscountPercent())
                .freeDelivery(tier.isFreeDelivery())
                .exclusiveDeals(tier.isExclusiveDeals())
                .earlyAccessSales(tier.isEarlyAccessSales())
                .prioritySupport(tier.isPrioritySupport())
                .exclusiveCouponCode(tier.getExclusiveCouponCode())
                .minOrderCount(tier.getMinOrderCount())
                .minMonthlyOrderValue(tier.getMinMonthlyOrderValue())
                .eligibleCohorts(tier.getEligibleCohorts())
                .build();
    }
}
