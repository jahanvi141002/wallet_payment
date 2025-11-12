package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.Merchant;
import com.aigreentick.walletpayment.model.Transaction;
import com.aigreentick.walletpayment.model.Wallet;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByWallet(Wallet wallet);
    List<Transaction> findByMerchant(Merchant merchant);
    List<Transaction> findByWalletAndStatus(Wallet wallet, String status);
    List<Transaction> findByMerchantAndStatus(Merchant merchant, String status);
    List<Transaction> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<Transaction> findByWalletAndCreatedAtBetween(Wallet wallet, LocalDateTime start, LocalDateTime end);
    List<Transaction> findByMerchantAndCreatedAtBetween(Merchant merchant, LocalDateTime start, LocalDateTime end);
}

