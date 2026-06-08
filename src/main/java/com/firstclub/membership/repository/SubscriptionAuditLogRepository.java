package com.firstclub.membership.repository;

import com.firstclub.membership.entity.SubscriptionAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionAuditLogRepository extends JpaRepository<SubscriptionAuditLog, Long> {

    List<SubscriptionAuditLog> findBySubscriptionIdOrderByCreatedAtDesc(Long subscriptionId);

    List<SubscriptionAuditLog> findByUserIdOrderByCreatedAtDesc(Long userId);
}
