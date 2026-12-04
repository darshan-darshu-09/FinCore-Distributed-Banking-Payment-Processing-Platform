package com.fincore.fraud.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FraudCheckResponse(
        Long id,
        String paymentReference,
        Long senderUserId,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        String decision,
        int riskScore,
        String reason,
        LocalDateTime evaluatedAt
) {
}