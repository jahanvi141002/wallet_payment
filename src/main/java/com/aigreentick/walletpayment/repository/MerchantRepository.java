package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.Merchant;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MerchantRepository extends MongoRepository<Merchant, String> {
    Optional<Merchant> findByUpiId(String upiId);
    boolean existsByUpiId(String upiId);
}

