package com.firstclub.membership.controller;

import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.MembershipPlanResponse;
import com.firstclub.membership.dto.response.TierConfigResponse;
import com.firstclub.membership.service.MembershipPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/membership")
@Tag(name = "Membership Catalog", description = "Browse available plans and tiers")
public class MembershipPlanController {

    private final MembershipPlanService planService;

    public MembershipPlanController(MembershipPlanService planService) {
        this.planService = planService;
    }

    @GetMapping("/plans")
    @Operation(summary = "Get all active membership plans")
    public ResponseEntity<ApiResponse<List<MembershipPlanResponse>>> getAllPlans() {
        return ResponseEntity.ok(ApiResponse.success(planService.getAllActivePlans()));
    }

    @GetMapping("/plans/{planId}")
    @Operation(summary = "Get a specific plan by ID")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> getPlan(@PathVariable Long planId) {
        return ResponseEntity.ok(ApiResponse.success(planService.getPlanById(planId)));
    }

    @GetMapping("/tiers")
    @Operation(summary = "Get all configured membership tiers with benefits")
    public ResponseEntity<ApiResponse<List<TierConfigResponse>>> getAllTiers() {
        return ResponseEntity.ok(ApiResponse.success(planService.getAllTiers()));
    }

    @GetMapping("/tiers/{tierLevel}")
    @Operation(summary = "Get a specific tier's benefits (SILVER | GOLD | PLATINUM)")
    public ResponseEntity<ApiResponse<TierConfigResponse>> getTier(@PathVariable String tierLevel) {
        return ResponseEntity.ok(ApiResponse.success(planService.getTierByLevel(tierLevel)));
    }
}
