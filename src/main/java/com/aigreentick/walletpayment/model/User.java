package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.Email;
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

@Document(collection = "users")
public class User {

    @Id
    private String userId;

    @NotBlank
    @Size(max = 255)
    @Field("full_name")
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 255)
    @Indexed(unique = true)
    @Field("email")
    private String email;

    @NotBlank
    @Size(max = 20)
    @Indexed(unique = true)
    @Field("mobile_number")
    private String mobileNumber;

    @Field("kyc_status")
    private String kycStatus; // PENDING, VERIFIED, REJECTED

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    // One-to-One relationship with Wallet (stored as reference)
    @DBRef
    @Field("wallet")
    private Wallet wallet;

    // One-to-Many relationship with Bank/FundingSource (stored as references)
    @DBRef
    @Field("funding_sources")
    private List<FundingSource> fundingSources;

    // One-to-Many relationship with SecurityLogs (stored as references)
    @DBRef
    @Field("security_logs")
    private List<SecurityLog> securityLogs;

    // Constructors
    public User() {
    }

    public User(String fullName, String email, String mobileNumber, String kycStatus) {
        this.fullName = fullName;
        this.email = email;
        this.mobileNumber = mobileNumber;
        this.kycStatus = kycStatus;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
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

    public Wallet getWallet() {
        return wallet;
    }

    public void setWallet(Wallet wallet) {
        this.wallet = wallet;
    }

    public List<FundingSource> getFundingSources() {
        return fundingSources;
    }

    public void setFundingSources(List<FundingSource> fundingSources) {
        this.fundingSources = fundingSources;
    }

    public List<SecurityLog> getSecurityLogs() {
        return securityLogs;
    }

    public void setSecurityLogs(List<SecurityLog> securityLogs) {
        this.securityLogs = securityLogs;
    }
}
