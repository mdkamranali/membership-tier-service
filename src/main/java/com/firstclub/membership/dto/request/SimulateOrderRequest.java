package com.firstclub.membership.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Simulates an order being placed by a user.
 * Used to drive tier evaluation without a real order service.
 */
public class SimulateOrderRequest {

    @NotNull
    private Long userId;

    @NotNull
    @Positive(message = "Order value must be positive")
    private BigDecimal orderValue;

    public SimulateOrderRequest() {}

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getOrderValue() { return orderValue; }
    public void setOrderValue(BigDecimal orderValue) { this.orderValue = orderValue; }
}
