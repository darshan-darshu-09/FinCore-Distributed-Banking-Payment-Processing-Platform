package com.fincore.ledger.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RecordLedgerRequest(
        @NotBlank(message = "Transaction reference is required")
        String transactionReference,

        @NotBlank(message = "Debit account number is required")
        String debitAccountNumber,

        @NotBlank(message = "Credit account number is required")
        String creditAccountNumber,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        @Digits(integer = 15, fraction = 2, message = "Invalid monetary amount")
        BigDecimal amount,

        String currency,
        String description
) {
}