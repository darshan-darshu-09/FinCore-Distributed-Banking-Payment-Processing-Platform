package com.fincore.payment.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FraudCheckEvent(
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