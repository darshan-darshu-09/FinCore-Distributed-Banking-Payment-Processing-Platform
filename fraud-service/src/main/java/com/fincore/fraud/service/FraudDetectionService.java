package com.fincore.fraud.service;

import com.fincore.fraud.config.FraudRuleProperties;
import com.fincore.fraud.dto.FraudCheckRequest;
import com.fincore.fraud.dto.FraudCheckResponse;
import com.fincore.fraud.entity.FraudDecision;
import com.fincore.fraud.entity.FraudRecord;
import com.fincore.fraud.repository.FraudRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class FraudDetectionService {

    private final FraudRecordRepository repository;
    private final FraudRuleProperties rules;

    public FraudDetectionService(FraudRecordRepository repository, FraudRuleProperties rules) {
        this.repository = repository;
        this.rules = rules;
    }

    @Transactional
    public FraudCheckResponse evaluate(FraudCheckRequest request) {
        BigDecimal amount = request.amount();
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(rules.getVelocityWindowMinutes());
        long recentTxCount = repository.countBySenderAccountNumberAndEvaluatedAtAfter(
                request.senderAccountNumber(), windowStart
        );

        FraudDecision decision;
        int riskScore;
        String reason;

        if (amount.compareTo(rules.getMaxTransactionLimit()) > 0) {
            decision = FraudDecision.REJECTED;
            riskScore = 95;
            reason = "Transaction amount exceeds maximum configured limit of INR " + rules.getMaxTransactionLimit();
        } else if (recentTxCount >= rules.getMaxTransactionsPerWindow()) {
            decision = FraudDecision.REJECTED;
            riskScore = 90;
            reason = "Velocity limit exceeded: " + (recentTxCount + 1)
                    + " transactions within " + rules.getVelocityWindowMinutes() + " minutes";
        } else if (amount.compareTo(rules.getLargeTransactionThreshold()) >= 0) {
            decision = FraudDecision.REVIEW;
            riskScore = 65;
            reason = "Unusually large transaction amount (>= INR " + rules.getLargeTransactionThreshold() + ")";
        } else if (recentTxCount >= rules.getReviewTransactionsPerWindow()) {
            decision = FraudDecision.REVIEW;
            riskScore = 55;
            reason = "High frequency activity: " + (recentTxCount + 1)
                    + " transactions within " + rules.getVelocityWindowMinutes() + " minutes";
        } else {
            decision = FraudDecision.APPROVED;
            riskScore = 10;
            reason = "Passed all fraud detection rules";
        }

        FraudRecord record = new FraudRecord(
                request.paymentReference(),
                request.senderUserId(),
                request.senderAccountNumber(),
                request.receiverAccountNumber(),
                amount,
                decision,
                riskScore,
                reason
        );

        return toResponse(repository.save(record));
    }

    public List<FraudCheckResponse> getFlaggedRecords() {
        return repository.findByDecisionNotOrderByEvaluatedAtDesc(FraudDecision.APPROVED).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<FraudCheckResponse> getFlaggedRecordsForUser(Long userId) {
        return repository.findBySenderUserIdAndDecisionNotOrderByEvaluatedAtDesc(userId, FraudDecision.APPROVED)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<FraudCheckResponse> getAllRecords() {
        return repository.findAllByOrderByEvaluatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    private FraudCheckResponse toResponse(FraudRecord r) {
        return new FraudCheckResponse(
                r.getId(),
                r.getPaymentReference(),
                r.getSenderUserId(),
                r.getSenderAccountNumber(),
                r.getReceiverAccountNumber(),
                r.getAmount(),
                r.getDecision().name(),
                r.getRiskScore(),
                r.getReason(),
                r.getEvaluatedAt()
        );
    }
}