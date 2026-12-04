package com.fincore.fraud.repository;

import com.fincore.fraud.entity.FraudDecision;
import com.fincore.fraud.entity.FraudRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FraudRecordRepository extends JpaRepository<FraudRecord, Long> {

    long countBySenderAccountNumberAndEvaluatedAtAfter(String senderAccountNumber, LocalDateTime since);

    List<FraudRecord> findByDecisionNotOrderByEvaluatedAtDesc(FraudDecision decision);

    List<FraudRecord> findBySenderUserIdAndDecisionNotOrderByEvaluatedAtDesc(Long senderUserId, FraudDecision decision);

    List<FraudRecord> findAllByOrderByEvaluatedAtDesc();
}