package com.fincore.notification.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long userId,
        String transactionReference,
        String eventType,
        String title,
        String message,
        String channel,
        boolean read,
        LocalDateTime createdAt
) {
}