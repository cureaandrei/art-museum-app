package com.museum.user.infrastructure.client;

import com.museum.user.application.dto.NotificationRequestDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public NotificationClient(RestTemplate restTemplate,
                              @Value("${museum.notification.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public void sendBulk(List<NotificationRequestDto> notifications) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<List<NotificationRequestDto>> entity = new HttpEntity<>(notifications, headers);
        try {
            restTemplate.postForEntity(baseUrl + "/api/notifications/bulk", entity, Void.class);
        } catch (RestClientException e) {
            // Don't fail the user-update transaction because the notification side failed.
            // The notification service is responsible for retries; we log and move on.
            log.warn("Failed to dispatch bulk notification: {}", e.getMessage());
        }
    }
}
