package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.Settlement;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SettlementRepository extends MongoRepository<Settlement, String> {
    List<Settlement> findByMerchantId(String merchantId);
    List<Settlement> findByMerchantIdAndStatus(String merchantId, String status);
    List<Settlement> findBySettlementDateBetween(LocalDate start, LocalDate end);
    Optional<Settlement> findByMerchantIdAndSettlementDate(String merchantId, LocalDate settlementDate);
}

