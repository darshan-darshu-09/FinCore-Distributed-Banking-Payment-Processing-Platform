package com.fincore.payment.repository;

import com.fincore.payment.entity.Payment;
import com.fincore.payment.entity.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);

    Optional<Payment> findByTransactionReference(String transactionReference);

    List<Payment> findBySenderUserIdOrReceiverUserIdOrderByCreatedAtDesc(Long senderUserId, Long receiverUserId);

    List<Payment> findBySenderAccountNumberOrReceiverAccountNumberOrderByCreatedAtDesc(
            String senderAccountNumber, String receiverAccountNumber);

    List<Payment> findAllByOrderByCreatedAtDesc();

    long countByStatus(PaymentStatus status);
}