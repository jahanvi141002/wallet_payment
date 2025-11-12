package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.DuplicateResourceException;
import com.aigreentick.walletpayment.exception.InvalidTransactionException;
import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.Settlement;
import com.aigreentick.walletpayment.model.Transaction;
import com.aigreentick.walletpayment.repository.SettlementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class SettlementService {

    @Autowired
    private SettlementRepository settlementRepository;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private TransactionService transactionService;

    /**
     * Create settlement for a merchant for a specific date
     */
    @Transactional
    public Settlement createSettlement(String merchantId, LocalDate settlementDate) {
        merchantService.getMerchantById(merchantId);

        // Check if settlement already exists for this date
        if (settlementRepository.findByMerchantIdAndSettlementDate(merchantId, settlementDate).isPresent()) {
            throw new DuplicateResourceException("Settlement already exists for merchant " + merchantId + " on date " + settlementDate);
        }

        List<Transaction> transactions = transactionService.getTransactionsByMerchantId(merchantId);
        List<Transaction> eligibleTransactions = transactions.stream()
                .filter(t -> t.getCreatedAt().toLocalDate().equals(settlementDate))
                .filter(t -> "SUCCESS".equals(t.getStatus()))
                .filter(t -> "DEBIT".equals(t.getTransactionType()) || "REFUND".equals(t.getTransactionType()))
                .toList();

        if (eligibleTransactions.isEmpty()) {
            throw new InvalidTransactionException("No eligible transactions found for settlement");
        }

        List<Transaction> debitTransactions = eligibleTransactions.stream()
                .filter(t -> "DEBIT".equals(t.getTransactionType()))
                .toList();
        
        List<Transaction> refundTransactions = eligibleTransactions.stream()
                .filter(t -> "REFUND".equals(t.getTransactionType()))
                .toList();

        BigDecimal totalDebitAmount = debitTransactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebitTaxableAmount = debitTransactions.stream()
                .map(t -> t.getTaxableAmount() != null ? t.getTaxableAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebitGstAmount = debitTransactions.stream()
                .map(t -> t.getGstAmount() != null ? t.getGstAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebitTaxAmount = debitTransactions.stream()
                .map(t -> t.getTaxAmount() != null ? t.getTaxAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRefundAmount = refundTransactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRefundTaxableAmount = refundTransactions.stream()
                .map(t -> t.getTaxableAmount() != null ? t.getTaxableAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRefundGstAmount = refundTransactions.stream()
                .map(t -> t.getGstAmount() != null ? t.getGstAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRefundTaxAmount = refundTransactions.stream()
                .map(t -> t.getTaxAmount() != null ? t.getTaxAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalAmount = totalDebitAmount.subtract(totalRefundAmount);
        BigDecimal totalTaxableAmount = totalDebitTaxableAmount.subtract(totalRefundTaxableAmount);
        BigDecimal totalGstAmount = totalDebitGstAmount.subtract(totalRefundGstAmount);
        BigDecimal totalTaxAmount = totalDebitTaxAmount.subtract(totalRefundTaxAmount);

        BigDecimal netSettlementAmount = totalAmount.subtract(totalTaxAmount);

        Settlement settlement = new Settlement();
        settlement.setMerchantId(merchantId);
        settlement.setTotalAmount(totalAmount);
        settlement.setTransactionCount(eligibleTransactions.size());
        settlement.setSettlementDate(settlementDate);
        settlement.setStatus("PENDING");
        settlement.setTotalTaxableAmount(totalTaxableAmount);
        settlement.setTotalGstAmount(totalGstAmount);
        settlement.setTotalTaxAmount(totalTaxAmount);
        settlement.setNetSettlementAmount(netSettlementAmount);

        return settlementRepository.save(settlement);
    }

    /**
     * Process settlement (mark as processed)
     */
    @Transactional
    public Settlement processSettlement(String settlementId) {
        Settlement settlement = getSettlementById(settlementId);
        
        if (!"PENDING".equals(settlement.getStatus())) {
            throw new InvalidTransactionException("Settlement is not in PENDING status");
        }

        settlement.setStatus("PROCESSED");
        settlement.setProcessedAt(LocalDateTime.now());

        return settlementRepository.save(settlement);
    }

    /**
     * Mark settlement as failed
     */
    @Transactional
    public Settlement failSettlement(String settlementId, String reason) {
        Settlement settlement = getSettlementById(settlementId);
        settlement.setStatus("FAILED");
        settlement.setProcessedAt(LocalDateTime.now());
        return settlementRepository.save(settlement);
    }

    /**
     * Get settlement by ID
     */
    public Settlement getSettlementById(String settlementId) {
        return settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("Settlement not found with id: " + settlementId));
    }

    /**
     * Get all settlements for a merchant
     */
    public List<Settlement> getSettlementsByMerchantId(String merchantId) {
        merchantService.getMerchantById(merchantId);
        return settlementRepository.findByMerchantId(merchantId);
    }

    /**
     * Get settlements by status
     */
    public List<Settlement> getSettlementsByMerchantIdAndStatus(String merchantId, String status) {
        merchantService.getMerchantById(merchantId);
        return settlementRepository.findByMerchantIdAndStatus(merchantId, status);
    }

    /**
     * Get pending settlements
     */
    public List<Settlement> getPendingSettlements(String merchantId) {
        merchantService.getMerchantById(merchantId);
        return settlementRepository.findByMerchantIdAndStatus(merchantId, "PENDING");
    }
}

