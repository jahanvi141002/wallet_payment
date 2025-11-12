package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "security_logs")
public class SecurityLog {

    @Id
    private String logId;

    @NotNull
    @DBRef
    @Field("user_id")
    private User user;

    @Size(max = 255)
    @Field("device_id")
    private String deviceId;

    @Size(max = 50)
    @Field("ip_address")
    private String ipAddress;

    @NotNull
    @Field("action_type")
    private String actionType; // LOGIN, PIN_VERIFY, OTP_SENT, OTP_VERIFY, LOGOUT

    @NotNull
    @Field("status")
    private String status; // SUCCESS, FAILED

    @CreatedDate
    @Field("timestamp")
    private LocalDateTime timestamp;

    // Constructors
    public SecurityLog() {
    }

    public SecurityLog(User user, String deviceId, String ipAddress, String actionType, String status) {
        this.user = user;
        this.deviceId = deviceId;
        this.ipAddress = ipAddress;
        this.actionType = actionType;
        this.status = status;
    }

    // Getters and Setters
    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
