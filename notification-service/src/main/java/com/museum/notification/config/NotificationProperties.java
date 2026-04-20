package com.museum.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "museum.notification")
public record NotificationProperties(
        String fromEmail,
        int maxRetries,
        long retryIntervalMs) {
}
