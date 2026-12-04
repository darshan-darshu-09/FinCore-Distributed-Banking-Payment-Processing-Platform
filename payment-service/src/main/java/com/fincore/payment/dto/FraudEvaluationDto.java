package com.fincore.payment.dto;

import java.math.BigDecimal;

public record FraudEvaluationDto(
        Long id,
        String paymentReference,
        Long senderUserId,
        String senderAccountNumber,
        String receiverAccountNumber,
        BigDecimal amount,
        String decision,
        int riskScore,
        String reason
) {
}