package com.museum.notification.application.dto;

import com.museum.notification.domain.model.NotificationChannel;
import com.museum.notification.domain.model.NotificationStatus;

import java.time.Instant;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        UUID recipientUserId,
        String recipientEmail,
        String recipientPhone,
        NotificationChannel channel,
        String subject,
        String message,
        NotificationStatus status,
        Instant sentAt,
        int retryCount,
        Instant createdAt) {
}
