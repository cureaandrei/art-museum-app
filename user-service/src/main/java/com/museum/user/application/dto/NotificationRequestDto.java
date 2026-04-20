package com.museum.user.application.dto;

import java.util.UUID;

/** Wire format for POST /api/notifications/bulk on the Notification Service. */
public record NotificationRequestDto(
        UUID recipientUserId,
        String recipientEmail,
        String recipientPhone,
        String channel,   // "EMAIL" or "SMS"
        String subject,
        String message) {
}
