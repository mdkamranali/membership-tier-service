package com.firstclub.membership.repository;

import com.firstclub.membership.entity.Subscription;
import com.firstclub.membership.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    /** Fetch the single active subscription for a user (at most one should exist). */
    Optional<Subscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);

    /** All subscriptions for a user (history). */
    List<Subscription> findByUserIdOrderByCreatedAtDesc(Long userId);

    /** Used by the expiry scheduler to find and expire stale subscriptions. */
    @Query("SELECT s FROM Subscription s WHERE s.status = 'ACTIVE' AND s.endDate <= :now")
    List<Subscription> findExpiredActiveSubscriptions(@Param("now") LocalDateTime now);
}
