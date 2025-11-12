package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.User;
import com.aigreentick.walletpayment.model.Wallet;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletRepository extends MongoRepository<Wallet, String> {
    Optional<Wallet> findByUser(User user);
    boolean existsByUser(User user);
}

