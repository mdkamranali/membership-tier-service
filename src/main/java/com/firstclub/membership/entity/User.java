package com.firstclub.membership.entity;

import com.firstclub.membership.enums.CohortType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Simplified User entity — represents a platform user.
 * In a real system this would integrate with an Auth service.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CohortType cohort;

    /** Total lifetime orders placed (maintained by order service / event). */
    @Column(nullable = false)
    private int totalOrderCount;

    /** Total spend in the current rolling month (updated by order events). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal currentMonthSpend;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public User() {}

    public User(Long id, String email, String name, CohortType cohort,
                int totalOrderCount, BigDecimal currentMonthSpend,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.cohort = cohort;
        this.totalOrderCount = totalOrderCount;
        this.currentMonthSpend = currentMonthSpend;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (currentMonthSpend == null) currentMonthSpend = BigDecimal.ZERO;
        if (cohort == null) cohort = CohortType.STANDARD;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public CohortType getCohort() { return cohort; }
    public int getTotalOrderCount() { return totalOrderCount; }
    public BigDecimal getCurrentMonthSpend() { return currentMonthSpend; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setId(Long id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setName(String name) { this.name = name; }
    public void setCohort(CohortType cohort) { this.cohort = cohort; }
    public void setTotalOrderCount(int totalOrderCount) { this.totalOrderCount = totalOrderCount; }
    public void setCurrentMonthSpend(BigDecimal currentMonthSpend) { this.currentMonthSpend = currentMonthSpend; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // ── Builder ───────────────────────────────────────────────────────────────

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String email;
        private String name;
        private CohortType cohort;
        private int totalOrderCount;
        private BigDecimal currentMonthSpend;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder cohort(CohortType cohort) { this.cohort = cohort; return this; }
        public Builder totalOrderCount(int totalOrderCount) { this.totalOrderCount = totalOrderCount; return this; }
        public Builder currentMonthSpend(BigDecimal currentMonthSpend) { this.currentMonthSpend = currentMonthSpend; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public User build() {
            User u = new User();
            u.id = this.id;
            u.email = this.email;
            u.name = this.name;
            u.cohort = this.cohort;
            u.totalOrderCount = this.totalOrderCount;
            u.currentMonthSpend = this.currentMonthSpend;
            u.createdAt = this.createdAt;
            u.updatedAt = this.updatedAt;
            return u;
        }
    }
}
