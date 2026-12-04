package com.fincore.account.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record InternalTransferRequest(
        @NotBlank(message = "Sender account number is required")
        String fromAccountNumber,

        @NotBlank(message = "Receiver account number is required")
        String toAccountNumber,

        @NotNull(message = "Transfer amount is required")
        @DecimalMin(value = "0.01", message = "Transfer amount must be greater than zero")
        @Digits(integer = 15, fraction = 2, message = "Invalid monetary amount")
        BigDecimal amount
) {
}