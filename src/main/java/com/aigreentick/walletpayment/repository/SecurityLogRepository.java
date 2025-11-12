package com.aigreentick.walletpayment.repository;

import com.aigreentick.walletpayment.model.SecurityLog;
import com.aigreentick.walletpayment.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SecurityLogRepository extends MongoRepository<SecurityLog, String> {
    List<SecurityLog> findByUser(User user);
    List<SecurityLog> findByUserAndActionType(User user, String actionType);
    List<SecurityLog> findByUserAndTimestampBetween(User user, LocalDateTime start, LocalDateTime end);
    List<SecurityLog> findByUserAndStatus(User user, String status);
}

