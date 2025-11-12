package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.DuplicateResourceException;
import com.aigreentick.walletpayment.exception.InvalidTransactionException;
import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.Merchant;
import com.aigreentick.walletpayment.model.Settlement;
import com.aigreentick.walletpayment.model.Transaction;
import com.aigreentick.walletpayment.repository.SettlementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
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
        Merchant merchant = merchantService.getMerchantById(merchantId);

        // Check if settlement already exists for this date
        if (settlementRepository.findByMerchantAndSettlementDate(merchant, settlementDate).isPresent()) {
            throw new DuplicateResourceException("Settlement already exists for merchant " + merchantId + " on date " + settlementDate);
        }

        // Get all successful transactions for the merchant on this date
        List<Transaction> transactions = transactionService.getTransactionsByMerchantId(merchantId);
        
        // Filter transactions for the settlement date and successful status
        List<Transaction> eligibleTransactions = transactions.stream()
                .filter(t -> t.getCreatedAt().toLocalDate().equals(settlementDate))
                .filter(t -> "SUCCESS".equals(t.getStatus()))
                .filter(t -> "DEBIT".equals(t.getTransactionType()))
                .toList();

        if (eligibleTransactions.isEmpty()) {
            throw new InvalidTransactionException("No eligible transactions found for settlement");
        }

        // Calculate totals
        BigDecimal totalAmount = eligibleTransactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalTaxableAmount = eligibleTransactions.stream()
                .map(t -> t.getTaxableAmount() != null ? t.getTaxableAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalGstAmount = eligibleTransactions.stream()
                .map(t -> t.getGstAmount() != null ? t.getGstAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalTaxAmount = eligibleTransactions.stream()
                .map(t -> t.getTaxAmount() != null ? t.getTaxAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Net settlement amount (after deducting tax/GST if applicable)
        // In some cases, merchant receives the full amount, tax is separate
        // Adjust based on business logic
        BigDecimal netSettlementAmount = totalAmount.subtract(totalTaxAmount);

        Settlement settlement = new Settlement();
        settlement.setMerchant(merchant);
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
        settlement.setProcessedAt(java.time.LocalDateTime.now());

        return settlementRepository.save(settlement);
    }

    /**
     * Mark settlement as failed
     */
    @Transactional
    public Settlement failSettlement(String settlementId, String reason) {
        Settlement settlement = getSettlementById(settlementId);
        settlement.setStatus("FAILED");
        settlement.setProcessedAt(java.time.LocalDateTime.now());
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
        Merchant merchant = merchantService.getMerchantById(merchantId);
        return settlementRepository.findByMerchant(merchant);
    }

    /**
     * Get settlements by status
     */
    public List<Settlement> getSettlementsByMerchantIdAndStatus(String merchantId, String status) {
        Merchant merchant = merchantService.getMerchantById(merchantId);
        return settlementRepository.findByMerchantAndStatus(merchant, status);
    }

    /**
     * Get pending settlements
     */
    public List<Settlement> getPendingSettlements(String merchantId) {
        Merchant merchant = merchantService.getMerchantById(merchantId);
        return settlementRepository.findByMerchantAndStatus(merchant, "PENDING");
    }
}

