package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.InsufficientBalanceException;
import com.aigreentick.walletpayment.exception.InvalidTransactionException;
import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.Merchant;
import com.aigreentick.walletpayment.model.Transaction;
import com.aigreentick.walletpayment.model.Wallet;
import com.aigreentick.walletpayment.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private WalletService walletService;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private FundingSourceService fundingSourceService;

    private static final BigDecimal DEFAULT_GST_RATE = new BigDecimal("18.00"); // 18% GST

    /**
     * Process a credit transaction (add money to wallet)
     */
    @Transactional
    public Transaction creditTransaction(String walletId, BigDecimal amount, String paymentType,
                                         String referenceId, String narration, String sourceId) {
        Wallet wallet = walletService.getWalletById(walletId);

        if (!walletService.isWalletActive(wallet.getUser().getUserId())) {
            throw new InvalidTransactionException("Wallet is not active");
        }

        // Calculate tax/GST
        BigDecimal[] taxCalculation = calculateTax(amount);
        BigDecimal taxableAmount = taxCalculation[0];
        BigDecimal gstAmount = taxCalculation[1];
        BigDecimal taxAmount = taxCalculation[2];

        Transaction transaction = new Transaction();
        transaction.setWallet(wallet);
        transaction.setTransactionType("CREDIT");
        transaction.setPaymentType(paymentType);
        transaction.setAmount(amount);
        transaction.setCurrency("INR");
        transaction.setStatus("SUCCESS");
        transaction.setReferenceId(referenceId);
        transaction.setNarration(narration);
        transaction.setTaxableAmount(taxableAmount);
        transaction.setGstAmount(gstAmount);
        transaction.setTaxAmount(taxAmount);
        transaction.setGstRate(DEFAULT_GST_RATE);

        if (sourceId != null) {
            transaction.setSource(fundingSourceService.getFundingSourceById(sourceId));
        }

        // Credit amount to wallet
        walletService.creditAmount(walletId, amount);

        return transactionRepository.save(transaction);
    }

    /**
     * Process a debit transaction (payment to merchant)
     */
    @Transactional
    public Transaction debitTransaction(String walletId, String merchantId, BigDecimal amount,
                                       String paymentType, String referenceId, String narration) {
        Wallet wallet = walletService.getWalletById(walletId);
        Merchant merchant = merchantService.getMerchantById(merchantId);

        if (!walletService.isWalletActive(wallet.getUser().getUserId())) {
            throw new InvalidTransactionException("Wallet is not active");
        }

        // Check balance
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance. Available: " + wallet.getBalance() + ", Required: " + amount);
        }

        // Calculate tax/GST
        BigDecimal[] taxCalculation = calculateTax(amount);
        BigDecimal taxableAmount = taxCalculation[0];
        BigDecimal gstAmount = taxCalculation[1];
        BigDecimal taxAmount = taxCalculation[2];

        Transaction transaction = new Transaction();
        transaction.setWallet(wallet);
        transaction.setMerchant(merchant);
        transaction.setTransactionType("DEBIT");
        transaction.setPaymentType(paymentType);
        transaction.setAmount(amount);
        transaction.setCurrency("INR");
        transaction.setStatus("SUCCESS");
        transaction.setReferenceId(referenceId);
        transaction.setNarration(narration);
        transaction.setTaxableAmount(taxableAmount);
        transaction.setGstAmount(gstAmount);
        transaction.setTaxAmount(taxAmount);
        transaction.setGstRate(DEFAULT_GST_RATE);

        // Debit amount from wallet
        walletService.debitAmount(walletId, amount);

        return transactionRepository.save(transaction);
    }

    /**
     * Process a refund transaction
     */
    @Transactional
    public Transaction refundTransaction(String originalTransactionId, String narration) {
        Transaction originalTransaction = getTransactionById(originalTransactionId);

        if (!"DEBIT".equals(originalTransaction.getTransactionType())) {
            throw new InvalidTransactionException("Refund can only be processed for debit transactions");
        }

        if (!"SUCCESS".equals(originalTransaction.getStatus())) {
            throw new InvalidTransactionException("Refund can only be processed for successful transactions");
        }

        Wallet wallet = originalTransaction.getWallet();
        Merchant merchant = originalTransaction.getMerchant();
        BigDecimal refundAmount = originalTransaction.getAmount();

        Transaction refundTransaction = new Transaction();
        refundTransaction.setWallet(wallet);
        refundTransaction.setMerchant(merchant);
        refundTransaction.setTransactionType("REFUND");
        refundTransaction.setPaymentType(originalTransaction.getPaymentType());
        refundTransaction.setAmount(refundAmount);
        refundTransaction.setCurrency(originalTransaction.getCurrency());
        refundTransaction.setStatus("SUCCESS");
        refundTransaction.setReferenceId("REFUND_" + originalTransactionId);
        refundTransaction.setNarration(narration != null ? narration : "Refund for transaction: " + originalTransactionId);
        refundTransaction.setTaxableAmount(originalTransaction.getTaxableAmount());
        refundTransaction.setGstAmount(originalTransaction.getGstAmount());
        refundTransaction.setTaxAmount(originalTransaction.getTaxAmount());
        refundTransaction.setGstRate(originalTransaction.getGstRate());

        // Credit amount back to wallet
        walletService.creditAmount(wallet.getWalletId(), refundAmount);

        return transactionRepository.save(refundTransaction);
    }

    /**
     * Process a peer-to-peer transfer
     */
    @Transactional
    public Transaction transferTransaction(String fromWalletId, String toWalletId, BigDecimal amount,
                                          String paymentType, String narration) {
        Wallet fromWallet = walletService.getWalletById(fromWalletId);
        Wallet toWallet = walletService.getWalletById(toWalletId);

        if (fromWalletId.equals(toWalletId)) {
            throw new InvalidTransactionException("Cannot transfer to the same wallet");
        }

        if (!walletService.isWalletActive(fromWallet.getUser().getUserId())) {
            throw new InvalidTransactionException("Source wallet is not active");
        }

        if (!walletService.isWalletActive(toWallet.getUser().getUserId())) {
            throw new InvalidTransactionException("Destination wallet is not active");
        }

        // Check balance
        if (fromWallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance. Available: " + fromWallet.getBalance() + ", Required: " + amount);
        }

        // Calculate tax/GST
        BigDecimal[] taxCalculation = calculateTax(amount);
        BigDecimal taxableAmount = taxCalculation[0];
        BigDecimal gstAmount = taxCalculation[1];
        BigDecimal taxAmount = taxCalculation[2];

        // Create debit transaction for sender
        Transaction debitTransaction = new Transaction();
        debitTransaction.setWallet(fromWallet);
        debitTransaction.setTransactionType("TRANSFER");
        debitTransaction.setPaymentType(paymentType);
        debitTransaction.setAmount(amount);
        debitTransaction.setCurrency("INR");
        debitTransaction.setStatus("SUCCESS");
        debitTransaction.setReferenceId("TRANSFER_TO_" + toWalletId);
        debitTransaction.setNarration(narration != null ? narration : "Transfer to wallet: " + toWalletId);
        debitTransaction.setTaxableAmount(taxableAmount);
        debitTransaction.setGstAmount(gstAmount);
        debitTransaction.setTaxAmount(taxAmount);
        debitTransaction.setGstRate(DEFAULT_GST_RATE);

        // Create credit transaction for receiver
        Transaction creditTransaction = new Transaction();
        creditTransaction.setWallet(toWallet);
        creditTransaction.setTransactionType("TRANSFER");
        creditTransaction.setPaymentType(paymentType);
        creditTransaction.setAmount(amount);
        creditTransaction.setCurrency("INR");
        creditTransaction.setStatus("SUCCESS");
        creditTransaction.setReferenceId("TRANSFER_FROM_" + fromWalletId);
        creditTransaction.setNarration("Transfer from wallet: " + fromWalletId);
        creditTransaction.setTaxableAmount(taxableAmount);
        creditTransaction.setGstAmount(gstAmount);
        creditTransaction.setTaxAmount(taxAmount);
        creditTransaction.setGstRate(DEFAULT_GST_RATE);

        // Debit from sender wallet
        walletService.debitAmount(fromWalletId, amount);
        // Credit to receiver wallet
        walletService.creditAmount(toWalletId, amount);

        // Save both transactions
        transactionRepository.save(debitTransaction);
        return transactionRepository.save(creditTransaction);
    }

    /**
     * Calculate tax and GST
     * Returns array: [taxableAmount, gstAmount, taxAmount]
     */
    private BigDecimal[] calculateTax(BigDecimal totalAmount) {
        // Assuming totalAmount includes GST
        // GST = (totalAmount * gstRate) / (100 + gstRate)
        // Taxable Amount = totalAmount - GST
        
        BigDecimal gstRate = DEFAULT_GST_RATE;
        BigDecimal divisor = BigDecimal.valueOf(100).add(gstRate);
        BigDecimal gstAmount = totalAmount.multiply(gstRate).divide(divisor, 2, RoundingMode.HALF_UP);
        BigDecimal taxableAmount = totalAmount.subtract(gstAmount);
        BigDecimal taxAmount = gstAmount; // In India, GST is the tax

        return new BigDecimal[]{taxableAmount, gstAmount, taxAmount};
    }

    /**
     * Get transaction by ID
     */
    public Transaction getTransactionById(String transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + transactionId));
    }

    /**
     * Get all transactions for a wallet
     */
    public List<Transaction> getTransactionsByWalletId(String walletId) {
        Wallet wallet = walletService.getWalletById(walletId);
        return transactionRepository.findByWallet(wallet);
    }

    /**
     * Get all transactions for a merchant
     */
    public List<Transaction> getTransactionsByMerchantId(String merchantId) {
        Merchant merchant = merchantService.getMerchantById(merchantId);
        return transactionRepository.findByMerchant(merchant);
    }

    /**
     * Get transactions by status
     */
    public List<Transaction> getTransactionsByWalletIdAndStatus(String walletId, String status) {
        Wallet wallet = walletService.getWalletById(walletId);
        return transactionRepository.findByWalletAndStatus(wallet, status);
    }

    /**
     * Update transaction status
     */
    @Transactional
    public Transaction updateTransactionStatus(String transactionId, String status) {
        Transaction transaction = getTransactionById(transactionId);
        transaction.setStatus(status);
        return transactionRepository.save(transaction);
    }
}

