package com.fincore.user.dto;

import jakarta.validation.constraints.NotBlank;

public record AssociateAccountRequest(
        @NotBlank(message = "Account number is required")
        String accountNumber
) {
}