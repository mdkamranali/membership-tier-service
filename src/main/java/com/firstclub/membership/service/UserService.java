package com.firstclub.membership.service;

import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.request.SimulateOrderRequest;
import com.firstclub.membership.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(CreateUserRequest request);

    UserResponse getUser(Long userId);

    List<UserResponse> getAllUsers();

    /**
     * Simulates an order being placed.
     * Increments order count + monthly spend, then re-evaluates tier automatically.
     */
    UserResponse simulateOrder(SimulateOrderRequest request);
}
