package com.firstclub.membership.controller;

import com.firstclub.membership.dto.request.CreateUserRequest;
import com.firstclub.membership.dto.request.SimulateOrderRequest;
import com.firstclub.membership.dto.response.ApiResponse;
import com.firstclub.membership.dto.response.UserResponse;
import com.firstclub.membership.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User management and order simulation")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Create a new user")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created", userService.createUser(request)));
    }

    @GetMapping
    @Operation(summary = "List all users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> listUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers()));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user details + evaluated tier")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUser(userId)));
    }

    @PostMapping("/simulate-order")
    @Operation(summary = "Simulate placing an order (increments order count + monthly spend)")
    public ResponseEntity<ApiResponse<UserResponse>> simulateOrder(
            @Valid @RequestBody SimulateOrderRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success("Order simulated, tier re-evaluated",
                        userService.simulateOrder(request)));
    }
}
