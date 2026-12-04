package com.fincore.payment.service;

import com.fincore.payment.dto.*;
import com.fincore.payment.entity.Payment;
import com.fincore.payment.entity.PaymentStatus;
import com.fincore.payment.event.FraudCheckEvent;
import com.fincore.payment.event.PaymentEvent;
import com.fincore.payment.exception.PaymentException;
import com.fincore.payment.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final ServiceClient serviceClient;
    private final PaymentEventPublisher eventPublisher;

    public PaymentService(PaymentRepository paymentRepository,
                          ServiceClient serviceClient,
                          PaymentEventPublisher eventPublisher) {
        this.paymentRepository = paymentRepository;
        this.serviceClient = serviceClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PaymentResponse processTransfer(Long senderUserId,
                                           String headerIdempotencyKey,
                                           PaymentTransferRequest request) {
        String idempotencyKey = resolveIdempotencyKey(headerIdempotencyKey, request.idempotencyKey());

        // Step 1: Prevent duplicate payment requests via idempotency key
        Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existingPayment.isPresent()) {
            log.info("Duplicate payment request detected for idempotencyKey={}", idempotencyKey);
            return toResponse(existingPayment.get(), true);
        }

        String senderAccNo = request.senderAccountNumber().trim();
        String receiverAccNo = request.receiverAccountNumber().trim();
        BigDecimal amount = request.amount().setScale(2, RoundingMode.HALF_UP);

        if (senderAccNo.equals(receiverAccNo)) {
            throw new PaymentException("Sender and receiver account numbers cannot be the same", HttpStatus.BAD_REQUEST);
        }

        // Step 2: Validate sender and receiver accounts
        AccountDetailsDto senderAccount = serviceClient.getAccount(senderAccNo);
        AccountDetailsDto receiverAccount = serviceClient.getAccount(receiverAccNo);

        if (!senderAccount.userId().equals(senderUserId)) {
            throw new PaymentException("You are not authorized to debit account " + senderAccNo, HttpStatus.FORBIDDEN);
        }

        String txRef = "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();

        Payment payment = new Payment();
        payment.setTransactionReference(txRef);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setSenderUserId(senderUserId);
        payment.setReceiverUserId(receiverAccount.userId());
        payment.setSenderAccountNumber(senderAccNo);
        payment.setReceiverAccountNumber(receiverAccNo);
        payment.setAmount(amount);
        payment.setCurrency(senderAccount.currency() != null ? senderAccount.currency() : "INR");
        payment.setDescription(request.description() != null ? request.description().trim() : "Fund transfer");
        payment.setStatus(PaymentStatus.INITIATED);
        payment = paymentRepository.save(payment);

        eventPublisher.publishPaymentInitiated(buildPaymentEvent("PAYMENT_INITIATED", payment, "Transfer initiated"));

        // Step 3: Validate account status and available balance
        if (!"ACTIVE".equalsIgnoreCase(senderAccount.status())) {
            return failPayment(payment, "Sender account is not active");
        }
        if (!"ACTIVE".equalsIgnoreCase(receiverAccount.status())) {
            return failPayment(payment, "Receiver account is not active");
        }
        if (senderAccount.balance().compareTo(amount) < 0) {
            return failPayment(payment, "Insufficient balance. Available: INR " + senderAccount.balance());
        }

        // Step 4: Evaluate fraud rules
        FraudEvaluationDto fraudResult = serviceClient.evaluateFraud(
                txRef, senderUserId, senderAccNo, receiverAccNo, amount
        );
        payment.setFraudDecision(fraudResult.decision());

        eventPublisher.publishFraudCheckResult(new FraudCheckEvent(
                txRef,
                senderUserId,
                senderAccNo,
                receiverAccNo,
                amount,
                fraudResult.decision(),
                fraudResult.riskScore(),
                fraudResult.reason(),
                LocalDateTime.now()
        ));

        if ("REJECTED".equalsIgnoreCase(fraudResult.decision())) {
            return failPayment(payment, "Rejected by Fraud Detection: " + fraudResult.reason());
        }

        if ("REVIEW".equalsIgnoreCase(fraudResult.decision())) {
            payment.setStatus(PaymentStatus.FLAGGED_REVIEW);
            payment.setFailureReason("Flagged for review: " + fraudResult.reason());
            Payment saved = paymentRepository.save(payment);
            eventPublisher.publishPaymentFailed(buildPaymentEvent("PAYMENT_FLAGGED", saved, saved.getFailureReason()));
            return toResponse(saved, false);
        }

        // Step 5: Execute atomic debit/credit transfer in Account Service
        try {
            serviceClient.executeAccountTransfer(senderAccNo, receiverAccNo, amount);
        } catch (PaymentException ex) {
            return failPayment(payment, ex.getMessage());
        }

        // Step 6: Record balanced double-entry records in Ledger Service
        try {
            serviceClient.recordLedgerEntries(
                    txRef,
                    senderAccNo,
                    receiverAccNo,
                    amount,
                    payment.getCurrency(),
                    payment.getDescription()
            );
        } catch (Exception ex) {
            log.error("Ledger recording failed for txRef={}: {}", txRef, ex.getMessage());
        }

        // Step 7: Mark payment COMPLETED and publish Kafka completion event
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setFailureReason(null);
        Payment completed = paymentRepository.save(payment);

        eventPublisher.publishPaymentCompleted(buildPaymentEvent(
                "PAYMENT_COMPLETED",
                completed,
                "Transfer of INR " + completed.getAmount() + " completed successfully"
        ));

        return toResponse(completed, false);
    }

    public List<PaymentResponse> getMyPayments(Long userId) {
        return paymentRepository.findBySenderUserIdOrReceiverUserIdOrderByCreatedAtDesc(userId, userId).stream()
                .map(p -> toResponse(p, false))
                .toList();
    }

    public List<PaymentResponse> getPaymentsByAccount(String accountNumber) {
        return paymentRepository
                .findBySenderAccountNumberOrReceiverAccountNumberOrderByCreatedAtDesc(accountNumber, accountNumber)
                .stream()
                .map(p -> toResponse(p, false))
                .toList();
    }

    public PaymentResponse getPaymentByReference(String transactionReference) {
        Payment payment = paymentRepository.findByTransactionReference(transactionReference)
                .orElseThrow(() -> new PaymentException("Payment not found: " + transactionReference, HttpStatus.NOT_FOUND));
        return toResponse(payment, false);
    }

    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(p -> toResponse(p, false))
                .toList();
    }

    public PaymentStatsResponse getPaymentStats() {
        List<Payment> all = paymentRepository.findAll();
        long completed = 0;
        long failed = 0;
        long flagged = 0;
        BigDecimal totalVolume = BigDecimal.ZERO;

        for (Payment p : all) {
            if (p.getStatus() == PaymentStatus.COMPLETED) {
                completed++;
                totalVolume = totalVolume.add(p.getAmount());
            } else if (p.getStatus() == PaymentStatus.FAILED) {
                failed++;
            } else if (p.getStatus() == PaymentStatus.FLAGGED_REVIEW) {
                flagged++;
            }
        }

        return new PaymentStatsResponse(all.size(), completed, failed, flagged, totalVolume);
    }

    private PaymentResponse failPayment(Payment payment, String reason) {
        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(reason);
        Payment saved = paymentRepository.save(payment);
        eventPublisher.publishPaymentFailed(buildPaymentEvent("PAYMENT_FAILED", saved, reason));
        return toResponse(saved, false);
    }

    private String resolveIdempotencyKey(String headerKey, String bodyKey) {
        if (headerKey != null && !headerKey.isBlank()) {
            return headerKey.trim();
        }
        if (bodyKey != null && !bodyKey.isBlank()) {
            return bodyKey.trim();
        }
        return "AUTO-" + UUID.randomUUID();
    }

    private PaymentEvent buildPaymentEvent(String eventType, Payment payment, String message) {
        return new PaymentEvent(
                eventType,
                payment.getTransactionReference(),
                payment.getSenderUserId(),
                payment.getReceiverUserId(),
                payment.getSenderAccountNumber(),
                payment.getReceiverAccountNumber(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus().name(),
                message,
                LocalDateTime.now()
        );
    }

    private PaymentResponse toResponse(Payment p, boolean duplicate) {
        return new PaymentResponse(
                p.getId(),
                p.getTransactionReference(),
                p.getIdempotencyKey(),
                p.getSenderUserId(),
                p.getReceiverUserId(),
                p.getSenderAccountNumber(),
                p.getReceiverAccountNumber(),
                p.getAmount(),
                p.getCurrency(),
                p.getDescription(),
                p.getStatus().name(),
                p.getFraudDecision(),
                p.getFailureReason(),
                duplicate,
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}