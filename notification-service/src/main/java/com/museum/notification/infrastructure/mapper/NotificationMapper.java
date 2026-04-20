package com.museum.notification.infrastructure.mapper;

import com.museum.notification.application.dto.NotificationDto;
import com.museum.notification.domain.model.Notification;
import com.museum.notification.infrastructure.persistence.NotificationJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationJpaEntity toJpa(Notification n) {
        NotificationJpaEntity e = new NotificationJpaEntity();
        e.setId(n.getId());
        e.setRecipientUserId(n.getRecipientUserId());
        e.setRecipientEmail(n.getRecipientEmail());
        e.setRecipientPhone(n.getRecipientPhone());
        e.setChannel(n.getChannel());
        e.setSubject(n.getSubject());
        e.setMessage(n.getMessage());
        e.setStatus(n.getStatus());
        e.setSentAt(n.getSentAt());
        e.setRetryCount(n.getRetryCount());
        e.setCreatedAt(n.getCreatedAt());
        return e;
    }

    public Notification toDomain(NotificationJpaEntity e) {
        return new Notification(
                e.getId(), e.getRecipientUserId(), e.getRecipientEmail(),
                e.getRecipientPhone(), e.getChannel(), e.getSubject(),
                e.getMessage(), e.getStatus(), e.getSentAt(),
                e.getRetryCount(), e.getCreatedAt());
    }

    public NotificationDto toDto(Notification n) {
        return new NotificationDto(
                n.getId(), n.getRecipientUserId(), n.getRecipientEmail(),
                n.getRecipientPhone(), n.getChannel(), n.getSubject(),
                n.getMessage(), n.getStatus(), n.getSentAt(),
                n.getRetryCount(), n.getCreatedAt());
    }
}
