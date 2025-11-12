package com.aigreentick.walletpayment.controller;

import com.aigreentick.walletpayment.dto.ApiResponse;
import com.aigreentick.walletpayment.model.SecurityLog;
import com.aigreentick.walletpayment.service.SecurityLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/security-logs")
public class SecurityLogController {

    @Autowired
    private SecurityLogService securityLogService;

    /**
     * Log a security event
     */
    @PostMapping
    public ResponseEntity<ApiResponse<SecurityLog>> logSecurityEvent(
            @RequestParam String userId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String ipAddress,
            @RequestParam String actionType,
            @RequestParam String status) {
        SecurityLog securityLog = securityLogService.logSecurityEvent(
                userId, deviceId, ipAddress, actionType, status);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Security event logged successfully", securityLog));
    }

    /**
     * Log login attempt
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<SecurityLog>> logLogin(
            @RequestParam String userId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String ipAddress,
            @RequestParam boolean success) {
        SecurityLog securityLog = securityLogService.logLogin(userId, deviceId, ipAddress, success);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Login attempt logged successfully", securityLog));
    }

    /**
     * Log PIN verification
     */
    @PostMapping("/pin-verify")
    public ResponseEntity<ApiResponse<SecurityLog>> logPinVerify(
            @RequestParam String userId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String ipAddress,
            @RequestParam boolean success) {
        SecurityLog securityLog = securityLogService.logPinVerify(userId, deviceId, ipAddress, success);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("PIN verification logged successfully", securityLog));
    }

    /**
     * Log OTP sent
     */
    @PostMapping("/otp-sent")
    public ResponseEntity<ApiResponse<SecurityLog>> logOtpSent(
            @RequestParam String userId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String ipAddress) {
        SecurityLog securityLog = securityLogService.logOtpSent(userId, deviceId, ipAddress);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("OTP sent logged successfully", securityLog));
    }

    /**
     * Log OTP verification
     */
    @PostMapping("/otp-verify")
    public ResponseEntity<ApiResponse<SecurityLog>> logOtpVerify(
            @RequestParam String userId,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String ipAddress,
            @RequestParam boolean success) {
        SecurityLog securityLog = securityLogService.logOtpVerify(userId, deviceId, ipAddress, success);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("OTP verification logged successfully", securityLog));
    }

    /**
     * Get security logs for a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<SecurityLog>>> getSecurityLogsByUserId(
            @PathVariable String userId) {
        List<SecurityLog> securityLogs = securityLogService.getSecurityLogsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Security logs retrieved successfully", securityLogs));
    }

    /**
     * Get security logs by action type
     */
    @GetMapping("/user/{userId}/action/{actionType}")
    public ResponseEntity<ApiResponse<List<SecurityLog>>> getSecurityLogsByUserIdAndActionType(
            @PathVariable String userId,
            @PathVariable String actionType) {
        List<SecurityLog> securityLogs = securityLogService.getSecurityLogsByUserIdAndActionType(userId, actionType);
        return ResponseEntity.ok(ApiResponse.success("Security logs retrieved successfully", securityLogs));
    }

    /**
     * Get failed security logs
     */
    @GetMapping("/user/{userId}/failed")
    public ResponseEntity<ApiResponse<List<SecurityLog>>> getFailedSecurityLogs(
            @PathVariable String userId) {
        List<SecurityLog> securityLogs = securityLogService.getFailedSecurityLogs(userId);
        return ResponseEntity.ok(ApiResponse.success("Failed security logs retrieved successfully", securityLogs));
    }

    /**
     * Get security log by ID
     */
    @GetMapping("/{logId}")
    public ResponseEntity<ApiResponse<SecurityLog>> getSecurityLogById(@PathVariable String logId) {
        SecurityLog securityLog = securityLogService.getSecurityLogById(logId);
        return ResponseEntity.ok(ApiResponse.success("Security log retrieved successfully", securityLog));
    }
}

