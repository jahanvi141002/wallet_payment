package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "merchants")
public class Merchant {

    @Id
    private String merchantId;

    @NotBlank
    @Size(max = 255)
    @Field("merchant_name")
    private String merchantName;

    @Size(max = 50)
    @Indexed(unique = true, sparse = true)
    @Field("upi_id")
    private String upiId;

    @Size(max = 50)
    @Field("bank_account_no")
    private String bankAccountNo;

    @Size(max = 20)
    @Field("ifsc_code")
    private String ifscCode;

    @Field("kyc_status")
    private String kycStatus; // PENDING, VERIFIED, REJECTED

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    // One-to-Many relationship with Transactions (stored as references)
    @DBRef
    @Field("transactions")
    private List<Transaction> transactions;

    // One-to-Many relationship with Settlements (stored as references)
    @DBRef
    @Field("settlements")
    private List<Settlement> settlements;

    // Constructors
    public Merchant() {
    }

    public Merchant(String merchantName, String upiId, String bankAccountNo, String ifscCode, String kycStatus) {
        this.merchantName = merchantName;
        this.upiId = upiId;
        this.bankAccountNo = bankAccountNo;
        this.ifscCode = ifscCode;
        this.kycStatus = kycStatus;
    }

    // Getters and Setters
    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public String getUpiId() {
        return upiId;
    }

    public void setUpiId(String upiId) {
        this.upiId = upiId;
    }

    public String getBankAccountNo() {
        return bankAccountNo;
    }

    public void setBankAccountNo(String bankAccountNo) {
        this.bankAccountNo = bankAccountNo;
    }

    public String getIfscCode() {
        return ifscCode;
    }

    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    public String getKycStatus() {
        return kycStatus;
    }

    public void setKycStatus(String kycStatus) {
        this.kycStatus = kycStatus;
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

    public List<Settlement> getSettlements() {
        return settlements;
    }

    public void setSettlements(List<Settlement> settlements) {
        this.settlements = settlements;
    }
}
