package com.firstclub.membership.repository;

import com.firstclub.membership.entity.TierConfig;
import com.firstclub.membership.enums.TierLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TierConfigRepository extends JpaRepository<TierConfig, Long> {

    Optional<TierConfig> findByTierLevel(TierLevel tierLevel);
}
