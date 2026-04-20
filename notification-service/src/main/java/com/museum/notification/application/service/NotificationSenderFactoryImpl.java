package com.museum.notification.application.service;

import com.museum.notification.domain.model.NotificationChannel;
import com.museum.notification.domain.service.NotificationSender;
import com.museum.notification.domain.service.NotificationSenderFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Factory Method implementation. Spring injects every NotificationSender bean,
 * we index them by channel and hand back the right one on demand. Adding a new
 * channel = adding a new @Component implementing NotificationSender. No edits here.
 */
@Component
public class NotificationSenderFactoryImpl implements NotificationSenderFactory {

    private final Map<NotificationChannel, NotificationSender> byChannel;

    public NotificationSenderFactoryImpl(List<NotificationSender> senders) {
        this.byChannel = senders.stream()
                .collect(Collectors.toUnmodifiableMap(NotificationSender::channel, Function.identity()));
    }

    @Override
    public NotificationSender getSender(NotificationChannel channel) {
        NotificationSender sender = byChannel.get(channel);
        if (sender == null) {
            throw new IllegalArgumentException("No sender registered for channel: " + channel);
        }
        return sender;
    }
}
