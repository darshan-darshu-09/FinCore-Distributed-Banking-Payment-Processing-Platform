package com.fincore.payment.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentEvent(
        String eventType,
        String transactionReference,
        Long senderUserId,
        Long receiverUserId,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        String currency,
        String status,
        String message,
        LocalDateTime timestamp
) {
}