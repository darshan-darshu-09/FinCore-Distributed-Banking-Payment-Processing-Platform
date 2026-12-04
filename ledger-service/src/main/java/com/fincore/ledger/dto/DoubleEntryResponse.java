package com.fincore.ledger.dto;

import java.math.BigDecimal;
import java.util.List;

public record DoubleEntryResponse(
        String transactionReference,
        BigDecimal totalDebit,
        BigDecimal totalCredit,
        boolean balanced,
        List<LedgerEntryResponse> entries
) {
}