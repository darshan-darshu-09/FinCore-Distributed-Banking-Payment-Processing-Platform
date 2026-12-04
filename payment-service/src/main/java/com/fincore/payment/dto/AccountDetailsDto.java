package com.fincore.payment.dto;

import java.math.BigDecimal;

public record AccountDetailsDto(
        Long id,
        String accountNumber,
        Long userId,
        String accountType,
        BigDecimal balance,
        String currency,
        String status
) {
}