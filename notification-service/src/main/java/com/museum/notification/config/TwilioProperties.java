package com.museum.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "museum.twilio")
public record TwilioProperties(
        String accountSid,
        String authToken,
        String fromNumber,
        boolean enabled) {
}
