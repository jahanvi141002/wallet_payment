package com.aigreentick.walletpayment.controller;

import com.aigreentick.walletpayment.dto.ApiResponse;
import com.aigreentick.walletpayment.dto.UserRequest;
import com.aigreentick.walletpayment.model.User;
import com.aigreentick.walletpayment.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Register a new user
     */
    @PostMapping
    public ResponseEntity<ApiResponse<User>> registerUser(@Valid @RequestBody UserRequest userRequest) {
        User user = new User();
        user.setFullName(userRequest.getFullName());
        user.setEmail(userRequest.getEmail());
        user.setMobileNumber(userRequest.getMobileNumber());
        user.setKycStatus(userRequest.getKycStatus());

        User savedUser = userService.registerUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", savedUser));
    }

    /**
     * Get user by ID
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable String userId) {
        User user = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    /**
     * Get user by email
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<User>> getUserByEmail(@PathVariable String email) {
        User user = userService.getUserByEmail(email);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    /**
     * Get user by mobile number
     */
    @GetMapping("/mobile/{mobileNumber}")
    public ResponseEntity<ApiResponse<User>> getUserByMobileNumber(@PathVariable String mobileNumber) {
        User user = userService.getUserByMobileNumber(mobileNumber);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    /**
     * Update user KYC status
     */
    @PutMapping("/{userId}/kyc-status")
    public ResponseEntity<ApiResponse<User>> updateKycStatus(
            @PathVariable String userId,
            @RequestParam String kycStatus) {
        User user = userService.updateKycStatus(userId, kycStatus);
        return ResponseEntity.ok(ApiResponse.success("KYC status updated successfully", user));
    }

    /**
     * Update user information
     */
    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<User>> updateUser(
            @PathVariable String userId,
            @Valid @RequestBody UserRequest userRequest) {
        User updatedUser = new User();
        updatedUser.setFullName(userRequest.getFullName());
        updatedUser.setEmail(userRequest.getEmail());
        updatedUser.setMobileNumber(userRequest.getMobileNumber());
        updatedUser.setKycStatus(userRequest.getKycStatus());

        User user = userService.updateUser(userId, updatedUser);
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", user));
    }

    /**
     * Get all users
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }
}

