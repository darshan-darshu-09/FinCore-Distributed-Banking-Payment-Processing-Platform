package com.fincore.fraud.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_records", indexes = {
        @Index(name = "idx_fraud_sender_time", columnList = "sender_account_number, evaluated_at"),
        @Index(name = "idx_fraud_decision", columnList = "decision")
})
public class FraudRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_reference", nullable = false, length = 64)
    private String paymentReference;

    @Column(name = "sender_user_id", nullable = false)
    private Long senderUserId;

    @Column(name = "sender_account_number", nullable = false, length = 30)
    private String senderAccountNumber;

    @Column(name = "receiver_account_number", nullable = false, length = 30)
    private String receiverAccountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FraudDecision decision;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private LocalDateTime evaluatedAt;

    @PrePersist
    protected void onCreate() {
        this.evaluatedAt = LocalDateTime.now();
    }

    public FraudRecord() {
    }

    public FraudRecord(String paymentReference,
                       Long senderUserId,
                       String senderAccountNumber,
                       String receiverAccountNumber,
                       BigDecimal amount,
                       FraudDecision decision,
                       int riskScore,
                       String reason) {
        this.paymentReference = paymentReference;
        this.senderUserId = senderUserId;
        this.senderAccountNumber = senderAccountNumber;
        this.receiverAccountNumber = receiverAccountNumber;
        this.amount = amount;
        this.decision = decision;
        this.riskScore = riskScore;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public Long getSenderUserId() {
        return senderUserId;
    }

    public String getSenderAccountNumber() {
        return senderAccountNumber;
    }

    public String getReceiverAccountNumber() {
        return receiverAccountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public FraudDecision getDecision() {
        return decision;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }
}