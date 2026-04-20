package com.museum.statistics.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "museum.artwork-service")
public record ArtworkServiceProperties(String baseUrl) {
}
