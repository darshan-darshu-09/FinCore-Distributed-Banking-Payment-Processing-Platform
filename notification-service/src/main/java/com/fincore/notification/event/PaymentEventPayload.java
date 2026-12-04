package com.fincore.notification.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PaymentEventPayload(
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