package com.firstclub.membership.service;

import com.firstclub.membership.dto.response.MembershipPlanResponse;
import com.firstclub.membership.dto.response.TierConfigResponse;

import java.util.List;

public interface MembershipPlanService {

    List<MembershipPlanResponse> getAllActivePlans();

    List<TierConfigResponse> getAllTiers();

    MembershipPlanResponse getPlanById(Long planId);

    TierConfigResponse getTierByLevel(String tierLevel);
}
