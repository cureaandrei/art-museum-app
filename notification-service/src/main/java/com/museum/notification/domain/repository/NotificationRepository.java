package com.museum.notification.domain.repository;

import com.museum.notification.domain.model.Notification;
import com.museum.notification.domain.model.NotificationStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepository {
    Notification save(Notification n);
    Optional<Notification> findById(UUID id);
    List<Notification> findByStatus(NotificationStatus status);
    List<Notification> findRetryable(int maxRetries);
    List<Notification> findAll();
}
