package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.FundingSource;
import com.aigreentick.walletpayment.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FundingSourceRepository extends MongoRepository<FundingSource, String> {
    List<FundingSource> findByUser(User user);
    List<FundingSource> findByUserAndStatus(User user, String status);
    Optional<FundingSource> findByUserAndSourceId(User user, String sourceId);
}

