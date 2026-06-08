package com.firstclub.membership.service.impl;

import com.firstclub.membership.dto.request.CancelSubscriptionRequest;
import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.entity.*;
import com.firstclub.membership.enums.SubscriptionStatus;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.exception.BusinessException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.*;
import com.firstclub.membership.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionServiceImpl.class);

    private final SubscriptionRepository subscriptionRepository;
    private final MembershipPlanRepository planRepository;
    private final TierConfigRepository tierConfigRepository;
    private final UserRepository userRepository;
    private final SubscriptionAuditLogRepository auditLogRepository;
    private final MembershipPlanServiceImpl planMapper;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository,
                                   MembershipPlanRepository planRepository,
                                   TierConfigRepository tierConfigRepository,
                                   UserRepository userRepository,
                                   SubscriptionAuditLogRepository auditLogRepository,
                                   MembershipPlanServiceImpl planMapper) {
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.tierConfigRepository = tierConfigRepository;
        this.userRepository = userRepository;
        this.auditLogRepository = auditLogRepository;
        this.planMapper = planMapper;
    }

    // ── Subscribe ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public SubscriptionResponse subscribe(SubscribeRequest request) {
        User user = findUserOrThrow(request.getUserId());

        // Enforce at-most-one active subscription per user
        subscriptionRepository.findByUserIdAndStatus(user.getId(), SubscriptionStatus.ACTIVE)
                .ifPresent(s -> {
                    throw new BusinessException(
                            "User already has an active subscription (id: " + s.getId() + "). " +
                            "Cancel it before subscribing to a new plan.");
                });

        MembershipPlan plan = planRepository
                .findByPlanTypeAndActiveTrue(request.getPlanType())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Active plan not found for type: " + request.getPlanType()));

        TierConfig tierConfig = tierConfigRepository
                .findByTierLevel(request.getTierLevel())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Tier config not found: " + request.getTierLevel()));

        LocalDateTime now = LocalDateTime.now();
        Subscription subscription = Subscription.builder()
                .user(user)
                .plan(plan)
                .tierLevel(tierConfig.getTierLevel())
                .status(SubscriptionStatus.ACTIVE)
                .startDate(now)
                .endDate(now.plusDays(plan.getDurationDays()))
                .build();

        subscription = subscriptionRepository.save(subscription);
        audit(subscription, "SUBSCRIBED", null,
                plan.getPlanType() + " | " + tierConfig.getTierLevel(), null);

        log.info("User {} subscribed to {} plan, tier: {}",
                user.getEmail(), plan.getPlanType(), tierConfig.getTierLevel());

        return toResponse(subscription);
    }

    // ── Change Tier ───────────────────────────────────────────────────────────

    @Override
    @Transactional
    public SubscriptionResponse changeTier(Long subscriptionId, ChangeTierRequest request) {
        Subscription subscription = findActiveSubscriptionOrThrow(subscriptionId);

        TierLevel currentTier = subscription.getTierLevel();
        TierLevel newTier = request.getNewTierLevel();

        if (currentTier == newTier) {
            throw new BusinessException("User is already on tier: " + newTier);
        }

        // Validate target tier config exists
        tierConfigRepository.findByTierLevel(newTier)
                .orElseThrow(() -> new ResourceNotFoundException("Tier config not found: " + newTier));

        String action = newTier.isHigherThan(currentTier) ? "TIER_UPGRADED" : "TIER_DOWNGRADED";

        subscription.setTierLevel(newTier);
        subscription.setTierChangedAt(LocalDateTime.now());
        subscription = subscriptionRepository.save(subscription);

        audit(subscription, action, currentTier.name(), newTier.name(), null);
        log.info("Subscription {} tier changed: {} → {} ({})",
                subscriptionId, currentTier, newTier, action);

        return toResponse(subscription);
    }

    // ── Cancel ────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public SubscriptionResponse cancel(Long subscriptionId, CancelSubscriptionRequest request) {
        Subscription subscription = findActiveSubscriptionOrThrow(subscriptionId);

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(
                request != null ? request.getReason() : null);

        subscription = subscriptionRepository.save(subscription);
        audit(subscription, "CANCELLED", SubscriptionStatus.ACTIVE.name(),
                SubscriptionStatus.CANCELLED.name(),
                request != null ? request.getReason() : null);

        log.info("Subscription {} cancelled for user {}",
                subscriptionId, subscription.getUser().getId());

        return toResponse(subscription);
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponse getActiveSubscription(Long userId) {
        findUserOrThrow(userId); // validates user exists
        Subscription subscription = subscriptionRepository
                .findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active subscription found for user: " + userId));
        return toResponse(subscription);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscriptionHistory(Long userId) {
        findUserOrThrow(userId);
        return subscriptionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ── Scheduler Hook ────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void expireStaleSubscriptions() {
        List<Subscription> expired =
                subscriptionRepository.findExpiredActiveSubscriptions(LocalDateTime.now());

        expired.forEach(sub -> {
            sub.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(sub);
            audit(sub, "EXPIRED", SubscriptionStatus.ACTIVE.name(),
                    SubscriptionStatus.EXPIRED.name(), "Auto-expired by scheduler");
            log.info("Subscription {} expired for user {}", sub.getId(), sub.getUser().getId());
        });

        if (!expired.isEmpty()) {
            log.info("Expired {} stale subscriptions", expired.size());
        }
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    private Subscription findActiveSubscriptionOrThrow(Long subscriptionId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", subscriptionId));

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new BusinessException(
                    "Subscription is not active (status: " + subscription.getStatus() + ")");
        }
        return subscription;
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private void audit(Subscription subscription, String action,
                       String fromState, String toState, String notes) {
        auditLogRepository.save(SubscriptionAuditLog.builder()
                .subscriptionId(subscription.getId())
                .userId(subscription.getUser().getId())
                .action(action)
                .fromState(fromState)
                .toState(toState)
                .notes(notes)
                .build());
    }

    // ── Response Mapping ──────────────────────────────────────────────────────

    private SubscriptionResponse toResponse(Subscription s) {
        long daysRemaining = s.getStatus() == SubscriptionStatus.ACTIVE
                ? Math.max(0, ChronoUnit.DAYS.between(LocalDateTime.now(), s.getEndDate()))
                : 0;

        TierConfig tierConfig = tierConfigRepository
                .findByTierLevel(s.getTierLevel())
                .orElse(null);

        return SubscriptionResponse.builder()
                .id(s.getId())
                .userId(s.getUser().getId())
                .userName(s.getUser().getName())
                .plan(planMapper.toResponse(s.getPlan()))
                .tierLevel(s.getTierLevel())
                .tierBenefits(tierConfig != null ? planMapper.toResponse(tierConfig) : null)
                .status(s.getStatus())
                .startDate(s.getStartDate())
                .endDate(s.getEndDate())
                .tierChangedAt(s.getTierChangedAt())
                .daysRemaining(daysRemaining)
                .active(s.isActive())
                .build();
    }
}
