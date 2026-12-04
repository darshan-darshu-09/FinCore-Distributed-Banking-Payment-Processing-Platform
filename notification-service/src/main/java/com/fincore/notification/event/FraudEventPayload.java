package com.fincore.notification.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FraudEventPayload(
        String transactionReference,
        Long senderUserId,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        String decision,
        int riskScore,
        String reason,
        LocalDateTime timestamp
) {
}