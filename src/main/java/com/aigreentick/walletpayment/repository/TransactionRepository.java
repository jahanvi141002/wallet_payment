package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByWalletId(String walletId);
    List<Transaction> findByMerchantId(String merchantId);
    List<Transaction> findByWalletIdAndStatus(String walletId, String status);
    List<Transaction> findByMerchantIdAndStatus(String merchantId, String status);
    List<Transaction> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    List<Transaction> findByWalletIdAndCreatedAtBetween(String walletId, LocalDateTime start, LocalDateTime end);
    List<Transaction> findByMerchantIdAndCreatedAtBetween(String merchantId, LocalDateTime start, LocalDateTime end);
}

