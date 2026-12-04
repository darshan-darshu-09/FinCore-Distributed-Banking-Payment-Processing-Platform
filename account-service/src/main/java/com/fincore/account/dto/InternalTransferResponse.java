package com.fincore.account.dto;

import java.math.BigDecimal;

public record InternalTransferResponse(
        String fromAccountNumber,
        String toAccountNumber,
        BigDecimal senderNewBalance,
        BigDecimal receiverNewBalance,
        String currency
) {
}