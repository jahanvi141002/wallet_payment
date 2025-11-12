package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.DuplicateResourceException;
import com.aigreentick.walletpayment.exception.InsufficientBalanceException;
import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.User;
import com.aigreentick.walletpayment.model.Wallet;
import com.aigreentick.walletpayment.repository.UserRepository;
import com.aigreentick.walletpayment.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a wallet for a user
     */
    @Transactional
    public Wallet createWallet(User user) {
        // Ensure user is loaded from database
        User dbUser = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + user.getUserId()));
        
        // Check if wallet already exists
        if (walletRepository.existsByUserId(user.getUserId())) {
            throw new DuplicateResourceException("Wallet already exists for user: " + user.getUserId());
        }

        Wallet wallet = new Wallet();
        wallet.setUserId(user.getUserId());
        wallet.setBalance(BigDecimal.ZERO);
        wallet.setWalletType("SEMI_CLOSED"); // Default wallet type
        wallet.setStatus("ACTIVE");

        Wallet savedWallet = walletRepository.save(wallet);
        
        // Update user with wallet ID
        dbUser.setWalletId(savedWallet.getWalletId());
        userRepository.save(dbUser);

        return savedWallet;
    }

    /**
     * Get wallet by user ID
     */
    public Wallet getWalletByUserId(String userId) {
        // Verify user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found for user id: " + userId));
    }

    /**
     * Get wallet by wallet ID
     */
    public Wallet getWalletById(String walletId) {
        return walletRepository.findById(walletId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found with id: " + walletId));
    }

    /**
     * Get wallet balance
     */
    public BigDecimal getBalance(String userId) {
        Wallet wallet = getWalletByUserId(userId);
        return wallet.getBalance();
    }

    /**
     * Credit amount to wallet
     */
    @Transactional
    public Wallet creditAmount(String walletId, BigDecimal amount) {
        Wallet wallet = getWalletById(walletId);
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    /**
     * Debit amount from wallet
     */
    @Transactional
    public Wallet debitAmount(String walletId, BigDecimal amount) {
        Wallet wallet = getWalletById(walletId);
        
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance. Available: " + wallet.getBalance() + ", Required: " + amount);
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        return walletRepository.save(wallet);
    }

    /**
     * Update wallet status
     */
    @Transactional
    public Wallet updateWalletStatus(String walletId, String status) {
        Wallet wallet = getWalletById(walletId);
        wallet.setStatus(status);
        return walletRepository.save(wallet);
    }

    /**
     * Update wallet type
     */
    @Transactional
    public Wallet updateWalletType(String walletId, String walletType) {
        Wallet wallet = getWalletById(walletId);
        wallet.setWalletType(walletType);
        return walletRepository.save(wallet);
    }

    /**
     * Check if wallet is active
     */
    public boolean isWalletActive(String userId) {
        try {
            Wallet wallet = getWalletByUserId(userId);
            return "ACTIVE".equals(wallet.getStatus());
        } catch (ResourceNotFoundException e) {
            return false;
        }
    }
}

