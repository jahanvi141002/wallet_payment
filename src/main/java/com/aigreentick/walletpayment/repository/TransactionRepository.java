package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {
    List<Transaction> findByWalletId(String walletId);
    List<Transaction> findByMerchantId(String merchantId);
    List<Transaction> findByWalletIdAndStatus(String walletId, String status);
    List<Transaction> findByMerchantIdAndStatus(String merchantId, String status);
}

