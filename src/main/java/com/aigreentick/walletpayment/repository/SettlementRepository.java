package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.Merchant;
import com.aigreentick.walletpayment.model.Settlement;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRepository extends MongoRepository<Settlement, String> {
    List<Settlement> findByMerchant(Merchant merchant);
    List<Settlement> findByMerchantAndStatus(Merchant merchant, String status);
    List<Settlement> findBySettlementDateBetween(LocalDate start, LocalDate end);
    Optional<Settlement> findByMerchantAndSettlementDate(Merchant merchant, LocalDate settlementDate);
}

