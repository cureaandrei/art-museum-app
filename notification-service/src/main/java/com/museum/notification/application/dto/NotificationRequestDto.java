package com.museum.notification.application.dto;

import com.museum.notification.domain.model.NotificationChannel;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record NotificationRequestDto(
        @NotNull UUID recipientUserId,
        String recipientEmail,
        String recipientPhone,
        @NotNull NotificationChannel channel,
        String subject,
        String message) {
}
