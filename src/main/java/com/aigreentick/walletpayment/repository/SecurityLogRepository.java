package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.SecurityLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SecurityLogRepository extends MongoRepository<SecurityLog, String> {
    List<SecurityLog> findByUserId(String userId);
    List<SecurityLog> findByUserIdAndActionType(String userId, String actionType);
    List<SecurityLog> findByUserIdAndTimestampBetween(String userId, LocalDateTime start, LocalDateTime end);
    List<SecurityLog> findByUserIdAndStatus(String userId, String status);
}

