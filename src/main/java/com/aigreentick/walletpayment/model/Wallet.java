package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "wallets")
public class Wallet {

    @Id
    private String walletId;

    @NotNull
    @Field("user_id")
    private String userId;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Field("balance")
    private BigDecimal balance;

    @Field("wallet_type")
    private String walletType; // CLOSED, SEMI_CLOSED, OPEN

    @Field("status")
    private String status; // ACTIVE, SUSPENDED, CLOSED

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    // Constructors
    public Wallet() {
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
    }

    public Wallet(String userId, BigDecimal balance, String walletType, String status) {
        this.userId = userId;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.walletType = walletType;
        this.status = status;
    }

    // Getters and Setters
    public String getWalletId() {
        return walletId;
    }

    public void setWalletId(String walletId) {
        this.walletId = walletId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getWalletType() {
        return walletType;
    }

    public void setWalletType(String walletType) {
        this.walletType = walletType;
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
