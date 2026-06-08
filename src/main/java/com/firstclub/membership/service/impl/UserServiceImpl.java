package com.firstclub.membership.service.impl;

import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.request.SimulateOrderRequest;
import com.firstclub.membership.dto.response.UserResponse;
import com.firstclub.membership.entity.User;
import com.firstclub.membership.enums.CohortType;
import com.firstclub.membership.enums.TierLevel;
import com.firstclub.membership.exception.BusinessException;
import com.firstclub.membership.exception.ResourceNotFoundException;
import com.firstclub.membership.repository.UserRepository;
import com.firstclub.membership.service.UserService;
import com.firstclub.membership.strategy.TierEvaluationEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final TierEvaluationEngine tierEvaluationEngine;

    public UserServiceImpl(UserRepository userRepository,
                           TierEvaluationEngine tierEvaluationEngine) {
        this.userRepository = userRepository;
        this.tierEvaluationEngine = tierEvaluationEngine;
    }

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BusinessException("User with email " + request.getEmail() + " already exists");
        }

        User user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .cohort(request.getCohort() != null ? request.getCohort() : CohortType.STANDARD)
                .totalOrderCount(0)
                .currentMonthSpend(BigDecimal.ZERO)
                .build();

        user = userRepository.save(user);
        log.info("Created user: {} (cohort: {})", user.getEmail(), user.getCohort());
        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        User user = findUserOrThrow(userId);
        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public UserResponse simulateOrder(SimulateOrderRequest request) {
        User user = findUserOrThrow(request.getUserId());

        // Update order stats
        user.setTotalOrderCount(user.getTotalOrderCount() + 1);
        user.setCurrentMonthSpend(user.getCurrentMonthSpend().add(request.getOrderValue()));
        user = userRepository.save(user);

        TierLevel newTier = tierEvaluationEngine.evaluateTier(user);
        log.info("User {} placed order ₹{}. New evaluated tier: {}",
                user.getEmail(), request.getOrderValue(), newTier);

        return toResponse(user, newTier);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private UserResponse toResponse(User user) {
        TierLevel evaluatedTier = tierEvaluationEngine.evaluateTier(user);
        return toResponse(user, evaluatedTier);
    }

    private UserResponse toResponse(User user, TierLevel evaluatedTier) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .cohort(user.getCohort())
                .totalOrderCount(user.getTotalOrderCount())
                .currentMonthSpend(user.getCurrentMonthSpend())
                .evaluatedTier(evaluatedTier)
                .build();
    }
}
