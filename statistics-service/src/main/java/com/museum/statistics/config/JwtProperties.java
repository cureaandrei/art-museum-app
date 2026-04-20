package com.museum.statistics.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "museum.jwt")
public record JwtProperties(String secret, String issuer) {
}
