package com.museum.user.application.service;

import com.museum.user.application.dto.NotificationRequestDto;
import com.museum.user.domain.model.User;
import com.museum.user.domain.service.NotificationTriggerService;
import com.museum.user.infrastructure.client.NotificationClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NotificationTriggerServiceImpl implements NotificationTriggerService {

    private static final String SUBJECT = "Your Museum account credentials were updated";
    private static final String BODY_TEMPLATE = """
            Hello %s,

            Your account credentials were just changed by an administrator. \
            If you did not request this change, please contact support immediately.

            Username: %s

            -- Museum Platform""";

    private final NotificationClient client;

    public NotificationTriggerServiceImpl(NotificationClient client) {
        this.client = client;
    }

    @Override
    public void notifyCredentialsChanged(User user) {
        String body = BODY_TEMPLATE.formatted(user.getFirstName(), user.getUsername());
        List<NotificationRequestDto> batch = new ArrayList<>(2);
        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            batch.add(new NotificationRequestDto(
                    user.getId(), user.getEmail(), null, "EMAIL", SUBJECT, body));
        }
        if (user.getPhone() != null && !user.getPhone().isBlank()) {
            batch.add(new NotificationRequestDto(
                    user.getId(), null, user.getPhone(), "SMS", SUBJECT, body));
        }
        if (!batch.isEmpty()) {
            client.sendBulk(batch);
        }
    }
}
