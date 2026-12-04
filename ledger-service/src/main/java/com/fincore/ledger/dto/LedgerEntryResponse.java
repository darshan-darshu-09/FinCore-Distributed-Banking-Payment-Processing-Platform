package com.fincore.ledger.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LedgerEntryResponse(
        Long id,
        String transactionReference,
        String accountNumber,
        String entryType,
        BigDecimal amount,
        String currency,
        String description,
        LocalDateTime createdAt
) {
}