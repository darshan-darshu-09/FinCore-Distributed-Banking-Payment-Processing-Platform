package com.fincore.payment.dto;

import java.math.BigDecimal;

public record PaymentStatsResponse(
        long totalTransactions,
        long completedTransactions,
        long failedTransactions,
        long flaggedTransactions,
        BigDecimal totalCompletedVolume
) {
}