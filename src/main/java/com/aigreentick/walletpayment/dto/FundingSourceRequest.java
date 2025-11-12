package com.aigreentick.walletpayment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class FundingSourceRequest {
    
    @NotBlank(message = "Source type is required (CARD, UPI, BANK_ACCOUNT)")
    private String sourceType;

    @Size(max = 255)
    private String providerName;

    @Size(max = 100)
    private String maskedAccount;

    private String status;

    // Getters and Setters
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
}

