package com.museum.notification.domain.service;

import com.museum.notification.domain.model.NotificationChannel;

/**
 * Factory Method pattern: returns the concrete sender for a given channel.
 * Decouples the dispatching logic from the EMAIL/SMS implementations.
 */
public interface NotificationSenderFactory {
    NotificationSender getSender(NotificationChannel channel);
}
