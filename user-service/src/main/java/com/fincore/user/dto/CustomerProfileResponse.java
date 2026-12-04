package com.fincore.user.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CustomerProfileResponse(
        Long id,
        Long userId,
        String fullName,
        String email,
        String phone,
        String address,
        String kycStatus,
        List<String> accountNumbers,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}