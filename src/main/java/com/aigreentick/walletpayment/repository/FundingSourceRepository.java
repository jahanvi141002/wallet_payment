package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.FundingSource;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FundingSourceRepository extends MongoRepository<FundingSource, String> {
    List<FundingSource> findByUserId(String userId);
    List<FundingSource> findByUserIdAndStatus(String userId, String status);
    Optional<FundingSource> findByUserIdAndSourceId(String userId, String sourceId);
}

