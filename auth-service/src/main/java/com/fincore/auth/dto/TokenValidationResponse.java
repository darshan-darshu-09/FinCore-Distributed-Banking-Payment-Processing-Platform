package com.fincore.auth.dto;

public record TokenValidationResponse(
        boolean valid,
        Long userId,
        String email,
        String role
) {
}