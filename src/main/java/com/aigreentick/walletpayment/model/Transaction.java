package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "transactions")
public class Transaction {

    @Id
    private String transactionId;

    @NotNull
    @Field("wallet_id")
    private String walletId;

    @Field("merchant_id")
    private String merchantId; // nullable if peer transfer

    @NotNull
    @Field("transaction_type")
    private String transactionType; // CREDIT, DEBIT, REFUND, TRANSFER

    @NotNull
    @Field("payment_type")
    private String paymentType; // DEBIT, CREDIT, UPI

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    @Field("amount")
    private BigDecimal amount;

    @Field("currency")
    private String currency = "INR";

    @Field("status")
    private String status; // SUCCESS, FAILED, PENDING

    @Size(max = 255)
    @Field("reference_id")
    private String referenceId; // external bank/UPI ID

    @Size(max = 500)
    @Field("narration")
    private String narration;

    // Tax/GST fields
    @Field("tax_amount")
    private BigDecimal taxAmount;

    @Field("gst_amount")
    private BigDecimal gstAmount;

    @Field("gst_rate")
    private BigDecimal gstRate; // GST rate percentage (e.g., 18.00 for 18%)

    @Field("taxable_amount")
    private BigDecimal taxableAmount; // Amount before tax

    @Field("source_id")
    private String sourceId; // if external funding

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    // Constructors
    public Transaction() {
    }

    public Transaction(String walletId, String merchantId, String transactionType, String paymentType,
                      BigDecimal amount, String currency, String status) {
        this.walletId = walletId;
        this.merchantId = merchantId;
        this.transactionType = transactionType;
        this.paymentType = paymentType;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

    // Getters and Setters
    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getWalletId() {
        return walletId;
    }

    public void setWalletId(String walletId) {
        this.walletId = walletId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(String paymentType) {
        this.paymentType = paymentType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getNarration() {
        return narration;
    }

    public void setNarration(String narration) {
        this.narration = narration;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(BigDecimal gstAmount) {
        this.gstAmount = gstAmount;
    }

    public BigDecimal getGstRate() {
        return gstRate;
    }

    public void setGstRate(BigDecimal gstRate) {
        this.gstRate = gstRate;
    }

    public BigDecimal getTaxableAmount() {
        return taxableAmount;
    }

    public void setTaxableAmount(BigDecimal taxableAmount) {
        this.taxableAmount = taxableAmount;
    }

    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
