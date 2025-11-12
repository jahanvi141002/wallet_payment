package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "funding_sources")
public class FundingSource {

    @Id
    private String sourceId;

    @NotNull
    @Field("user_id")
    private String userId;

    @NotBlank
    @Field("source_type")
    private String sourceType; // CARD, UPI, BANK_ACCOUNT

    @Size(max = 255)
    @Field("provider_name")
    private String providerName;

    @Size(max = 100)
    @Field("masked_account")
    private String maskedAccount;

    @Field("status")
    private String status; // ACTIVE, INACTIVE, BLOCKED

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    // Constructors
    public FundingSource() {
    }

    public FundingSource(String userId, String sourceType, String providerName, String maskedAccount, String status) {
        this.userId = userId;
        this.sourceType = sourceType;
        this.providerName = providerName;
        this.maskedAccount = maskedAccount;
        this.status = status;
    }

    // Getters and Setters
    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getProviderName() {
        return providerName;
    }

    public void setProviderName(String providerName) {
        this.providerName = providerName;
    }

    public String getMaskedAccount() {
        return maskedAccount;
    }

    public void setMaskedAccount(String maskedAccount) {
        this.maskedAccount = maskedAccount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
