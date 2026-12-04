package com.fincore.account.dto;

import com.fincore.account.entity.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

public record CreateAccountRequest(
        AccountType accountType,

        @DecimalMin(value = "0.00", message = "Initial deposit cannot be negative")
        @Digits(integer = 15, fraction = 2, message = "Invalid monetary amount")
        BigDecimal initialDeposit
) {
}