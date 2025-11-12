package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.SecurityLog;
import com.aigreentick.walletpayment.model.User;
import com.aigreentick.walletpayment.repository.SecurityLogRepository;
import com.aigreentick.walletpayment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SecurityLogService {

    @Autowired
    private SecurityLogRepository securityLogRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Log a security event
     */
    @Transactional
    public SecurityLog logSecurityEvent(String userId, String deviceId, String ipAddress,
                                       String actionType, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        SecurityLog securityLog = new SecurityLog();
        securityLog.setUser(user);
        securityLog.setDeviceId(deviceId);
        securityLog.setIpAddress(ipAddress);
        securityLog.setActionType(actionType);
        securityLog.setStatus(status);

        return securityLogRepository.save(securityLog);
    }

    /**
     * Log login attempt
     */
    @Transactional
    public SecurityLog logLogin(String userId, String deviceId, String ipAddress, boolean success) {
        return logSecurityEvent(userId, deviceId, ipAddress, "LOGIN", success ? "SUCCESS" : "FAILED");
    }

    /**
     * Log PIN verification
     */
    @Transactional
    public SecurityLog logPinVerify(String userId, String deviceId, String ipAddress, boolean success) {
        return logSecurityEvent(userId, deviceId, ipAddress, "PIN_VERIFY", success ? "SUCCESS" : "FAILED");
    }

    /**
     * Log OTP sent
     */
    @Transactional
    public SecurityLog logOtpSent(String userId, String deviceId, String ipAddress) {
        return logSecurityEvent(userId, deviceId, ipAddress, "OTP_SENT", "SUCCESS");
    }

    /**
     * Log OTP verification
     */
    @Transactional
    public SecurityLog logOtpVerify(String userId, String deviceId, String ipAddress, boolean success) {
        return logSecurityEvent(userId, deviceId, ipAddress, "OTP_VERIFY", success ? "SUCCESS" : "FAILED");
    }

    /**
     * Log logout
     */
    @Transactional
    public SecurityLog logLogout(String userId, String deviceId, String ipAddress) {
        return logSecurityEvent(userId, deviceId, ipAddress, "LOGOUT", "SUCCESS");
    }

    /**
     * Get security logs for a user
     */
    public List<SecurityLog> getSecurityLogsByUserId(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return securityLogRepository.findByUser(user);
    }

    /**
     * Get security logs by action type
     */
    public List<SecurityLog> getSecurityLogsByUserIdAndActionType(String userId, String actionType) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return securityLogRepository.findByUserAndActionType(user, actionType);
    }

    /**
     * Get security logs within a time range
     */
    public List<SecurityLog> getSecurityLogsByUserIdAndTimeRange(String userId, LocalDateTime start, LocalDateTime end) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return securityLogRepository.findByUserAndTimestampBetween(user, start, end);
    }

    /**
     * Get failed security logs
     */
    public List<SecurityLog> getFailedSecurityLogs(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return securityLogRepository.findByUserAndStatus(user, "FAILED");
    }

    /**
     * Get security log by ID
     */
    public SecurityLog getSecurityLogById(String logId) {
        return securityLogRepository.findById(logId)
                .orElseThrow(() -> new ResourceNotFoundException("Security log not found with id: " + logId));
    }
}

