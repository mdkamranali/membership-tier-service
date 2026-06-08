package com.firstclub.membership.dto.request;

/**
 * Optional cancellation reason payload.
 */
public class CancelSubscriptionRequest {

    private String reason;

    public CancelSubscriptionRequest() {}

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
