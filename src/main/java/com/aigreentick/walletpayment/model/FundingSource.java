package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "funding_sources")
public class FundingSource {

    @Id
    private String sourceId;

    @NotNull
    @DBRef
    @Field("user_id")
    private User user;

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

    // One-to-Many relationship with Transactions (stored as references)
    @DBRef
    @Field("transactions")
    private List<Transaction> transactions;

    // Constructors
    public FundingSource() {
    }

    public FundingSource(User user, String sourceType, String providerName, String maskedAccount, String status) {
        this.user = user;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }
}
