package com.museum.notification.domain.service;

import com.museum.notification.domain.model.Notification;
import com.museum.notification.domain.model.NotificationChannel;

/**
 * Adapter pattern: a uniform internal interface that adapts external delivery
 * mechanisms (SMTP via JavaMailSender, SMS via Twilio API) to a single contract.
 */
public interface NotificationSender {
    NotificationChannel channel();
    void send(Notification notification);
}
