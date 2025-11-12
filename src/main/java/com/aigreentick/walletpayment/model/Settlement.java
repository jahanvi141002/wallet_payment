package com.aigreentick.walletpayment.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Document(collection = "settlements")
public class Settlement {

    @Id
    private String settlementId;

    @NotNull
    @DBRef
    @Field("merchant_id")
    private Merchant merchant;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    @Field("total_amount")
    private BigDecimal totalAmount;

    @NotNull
    @Field("transaction_count")
    private Integer transactionCount;

    @NotNull
    @Field("settlement_date")
    private LocalDate settlementDate;

    @Field("status")
    private String status; // PENDING, PROCESSED, FAILED

    // Tax/GST fields
    @Field("total_tax_amount")
    private BigDecimal totalTaxAmount;

    @Field("total_gst_amount")
    private BigDecimal totalGstAmount;

    @Field("total_taxable_amount")
    private BigDecimal totalTaxableAmount; // Total amount before tax

    @Field("net_settlement_amount")
    private BigDecimal netSettlementAmount; // Amount after deducting tax/GST

    @CreatedDate
    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("processed_at")
    private LocalDateTime processedAt;

    // Constructors
    public Settlement() {
    }

    public Settlement(Merchant merchant, BigDecimal totalAmount, Integer transactionCount,
                     LocalDate settlementDate, String status) {
        this.merchant = merchant;
        this.totalAmount = totalAmount;
        this.transactionCount = transactionCount;
        this.settlementDate = settlementDate;
        this.status = status;
    }

    // Getters and Setters
    public String getSettlementId() {
        return settlementId;
    }

    public void setSettlementId(String settlementId) {
        this.settlementId = settlementId;
    }

    public Merchant getMerchant() {
        return merchant;
    }

    public void setMerchant(Merchant merchant) {
        this.merchant = merchant;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getTransactionCount() {
        return transactionCount;
    }

    public void setTransactionCount(Integer transactionCount) {
        this.transactionCount = transactionCount;
    }

    public LocalDate getSettlementDate() {
        return settlementDate;
    }

    public void setSettlementDate(LocalDate settlementDate) {
        this.settlementDate = settlementDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalTaxAmount() {
        return totalTaxAmount;
    }

    public void setTotalTaxAmount(BigDecimal totalTaxAmount) {
        this.totalTaxAmount = totalTaxAmount;
    }

    public BigDecimal getTotalGstAmount() {
        return totalGstAmount;
    }

    public void setTotalGstAmount(BigDecimal totalGstAmount) {
        this.totalGstAmount = totalGstAmount;
    }

    public BigDecimal getTotalTaxableAmount() {
        return totalTaxableAmount;
    }

    public void setTotalTaxableAmount(BigDecimal totalTaxableAmount) {
        this.totalTaxableAmount = totalTaxableAmount;
    }

    public BigDecimal getNetSettlementAmount() {
        return netSettlementAmount;
    }

    public void setNetSettlementAmount(BigDecimal netSettlementAmount) {
        this.netSettlementAmount = netSettlementAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
