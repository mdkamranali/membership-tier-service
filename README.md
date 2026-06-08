# FirstClub Membership Tier Service

A production-ready Spring Boot backend for FirstClub's tiered membership program.

## Architecture Overview

```
Controller (REST) → Service (business logic) → Repository (JPA/H2)
                         ↕
              Strategy Pattern (tier evaluation)
```

### Key Design Decisions

| Concern | Approach |
|---|---|
| Tier Criteria | **Strategy Pattern** — each criterion (order count, monthly spend, cohort) is an independent `TierEvaluationStrategy` bean. Adding a new criterion = new class + `@Component`. Zero changes to existing code (OCP). |
| Concurrency | `@Version` on `Subscription` provides **optimistic locking**. Concurrent tier changes return HTTP 409 instead of silently overwriting. |
| Config | All tier benefits and thresholds live in `TierConfig` DB rows — no hardcoding. Change Gold's discount from 10% to 12% via DB, not a deploy. |
| Expiry | A `@Scheduled` job runs every 5 minutes to mark expired subscriptions. |
| API | Uniform `ApiResponse<T>` envelope on all endpoints. |

---

## Running Locally

**Prerequisites:** Java 17+, Maven 3.8+

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080** with an H2 in-memory database and seeds demo data automatically.

### Useful URLs

| URL | Description |
|---|---|
| `http://localhost:8080/swagger-ui.html` | Interactive API docs (Swagger UI) |
| `http://localhost:8080/h2-console` | H2 DB console (JDBC URL: `jdbc:h2:mem:membershipdb`) |

---

## API Reference

### Membership Catalog

```
GET  /api/v1/membership/plans           → List all active plans
GET  /api/v1/membership/plans/{id}      → Get plan by ID
GET  /api/v1/membership/tiers           → List all tiers with benefits
GET  /api/v1/membership/tiers/{level}   → Get tier (SILVER|GOLD|PLATINUM)
```

### Subscriptions

```
POST   /api/v1/subscriptions                          → Subscribe to a plan
PATCH  /api/v1/subscriptions/{id}/tier                → Upgrade / downgrade tier
DELETE /api/v1/subscriptions/{id}                     → Cancel subscription
GET    /api/v1/subscriptions/users/{userId}/active    → Current subscription
GET    /api/v1/subscriptions/users/{userId}/history   → Subscription history
```

### Users

```
POST /api/v1/users                  → Create a user
GET  /api/v1/users                  → List all users
GET  /api/v1/users/{id}             → Get user + evaluated tier
POST /api/v1/users/simulate-order   → Simulate an order (drives tier re-evaluation)
```

---

## Demo Walkthrough

### 1. Subscribe

```bash
curl -X POST http://localhost:8080/api/v1/subscriptions \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"planType":"YEARLY","tierLevel":"SILVER"}'
```

### 2. Upgrade tier

```bash
curl -X PATCH http://localhost:8080/api/v1/subscriptions/1/tier \
  -H "Content-Type: application/json" \
  -d '{"newTierLevel":"GOLD"}'
```

### 3. Simulate orders to trigger auto tier evaluation

```bash
# Place a ₹22,000 order — user gets evaluated as PLATINUM
curl -X POST http://localhost:8080/api/v1/users/simulate-order \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"orderValue":22000}'
```

### 4. Cancel

```bash
curl -X DELETE http://localhost:8080/api/v1/subscriptions/1 \
  -H "Content-Type: application/json" \
  -d '{"reason":"Switching plan"}'
```

---

## Membership Plans (seeded)

| Plan | Price | Duration |
|---|---|---|
| Monthly | ₹299 | 30 days |
| Quarterly | ₹749 | 90 days |
| Yearly | ₹2,399 | 365 days |

## Tier Benefits (seeded, fully configurable in DB)

| Feature | Silver | Gold | Platinum |
|---|---|---|---|
| Discount | 5% | 10% | 20% |
| Free Delivery | ✗ | ✓ | ✓ |
| Exclusive Deals | ✗ | ✓ | ✓ |
| Early Access | ✗ | ✗ | ✓ |
| Priority Support | ✗ | ✗ | ✓ |
| Coupon | — | GOLD10 | PLAT20 |

## Tier Eligibility Criteria (any one qualifies)

| Tier | Orders | Monthly Spend | Cohorts |
|---|---|---|---|
| Silver | 0+ (everyone) | ₹0+ | STANDARD, EARLY_ADOPTER |
| Gold | ≥10 orders | ≥₹5,000/month | INFLUENCER |
| Platinum | ≥50 orders | ≥₹20,000/month | VIP, CORPORATE |

---

## Project Structure

```
src/main/java/com/firstclub/membership/
├── MembershipApplication.java
├── config/
│   ├── DataSeeder.java          # Seeds plans, tiers, demo users on startup
│   └── OpenApiConfig.java
├── controller/
│   ├── MembershipPlanController.java
│   ├── SubscriptionController.java
│   └── UserController.java
├── dto/
│   ├── request/                 # Inbound payloads
│   └── response/                # Outbound shapes (ApiResponse envelope)
├── entity/
│   ├── MembershipPlan.java      # Plan catalog (Monthly/Quarterly/Yearly)
│   ├── TierConfig.java          # Fully configurable tier benefits + thresholds
│   ├── User.java
│   ├── Subscription.java        # @Version for optimistic locking
│   └── SubscriptionAuditLog.java
├── enums/
│   ├── PlanType.java
│   ├── TierLevel.java           # SILVER < GOLD < PLATINUM (ordinal-based)
│   ├── SubscriptionStatus.java
│   └── CohortType.java
├── exception/
│   ├── BusinessException.java
│   ├── ResourceNotFoundException.java
│   └── GlobalExceptionHandler.java  # Handles OptimisticLockException → HTTP 409
├── repository/                  # Spring Data JPA repositories
├── scheduler/
│   └── SubscriptionExpiryScheduler.java  # fixedDelay every 5 min
├── service/
│   ├── MembershipPlanService.java
│   ├── SubscriptionService.java
│   ├── UserService.java
│   └── impl/
└── strategy/
    ├── TierEvaluationStrategy.java      # Interface (OCP boundary)
    ├── OrderCountTierStrategy.java      # Criterion 1: lifetime orders
    ├── MonthlySpendTierStrategy.java    # Criterion 2: monthly spend
    ├── CohortTierStrategy.java          # Criterion 3: user cohort
    └── TierEvaluationEngine.java        # Orchestrates all strategies
```

---

## Running Tests

```bash
mvn test
```

16 tests covering:
- Subscribe / duplicate-subscribe guard
- Tier upgrade, downgrade, same-tier guard
- Cancellation and double-cancel guard
- Active subscription fetch, history fetch
- Tier evaluation for all 3 criteria (order count, monthly spend, cohort)
