package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.CancelSubscriptionRequest;
import com.firstclub.membership.dto.request.ChangeTierRequest;
import com.firstclub.membership.dto.request.SubscribeRequest;
import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.SubscriptionResponse;
import com.firstclub.membership.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Subscriptions", description = "Subscribe, upgrade, downgrade, and cancel memberships")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    @Operation(summary = "Subscribe to a membership plan + tier")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @Valid @RequestBody SubscribeRequest request) {
        SubscriptionResponse response = subscriptionService.subscribe(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Subscription created successfully", response));
    }

    @PatchMapping("/{subscriptionId}/tier")
    @Operation(summary = "Upgrade or downgrade the membership tier")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> changeTier(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody ChangeTierRequest request) {
        SubscriptionResponse response = subscriptionService.changeTier(subscriptionId, request);
        return ResponseEntity.ok(ApiResponse.success("Tier changed successfully", response));
    }

    @DeleteMapping("/{subscriptionId}")
    @Operation(summary = "Cancel an active subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancel(
            @PathVariable Long subscriptionId,
            @RequestBody(required = false) CancelSubscriptionRequest request) {
        SubscriptionResponse response = subscriptionService.cancel(subscriptionId, request);
        return ResponseEntity.ok(ApiResponse.success("Subscription cancelled", response));
    }

    @GetMapping("/users/{userId}/active")
    @Operation(summary = "Get the active subscription for a user")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getActive(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(subscriptionService.getActiveSubscription(userId)));
    }

    @GetMapping("/users/{userId}/history")
    @Operation(summary = "Get the full subscription history for a user")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getHistory(
            @PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(subscriptionService.getSubscriptionHistory(userId)));
    }
}
