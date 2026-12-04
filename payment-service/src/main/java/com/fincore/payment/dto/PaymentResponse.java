package com.fincore.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        String transactionReference,
        String idempotencyKey,
        Long senderUserId,
        Long receiverUserId,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        String currency,
        String description,
        String status,
        String fraudDecision,
        String failureReason,
        boolean duplicateRequest,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}