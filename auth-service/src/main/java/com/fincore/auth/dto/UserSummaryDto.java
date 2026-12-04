package com.fincore.auth.dto;

import java.time.LocalDateTime;

public record UserSummaryDto(
        Long id,
        String fullName,
        String email,
        String role,
        boolean active,
        LocalDateTime createdAt
) {
}