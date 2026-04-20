package com.museum.notification.application.service;

import com.museum.notification.application.dto.NotificationDto;
import com.museum.notification.application.dto.NotificationRequestDto;
import com.museum.notification.config.NotificationProperties;
import com.museum.notification.domain.model.Notification;
import com.museum.notification.domain.repository.NotificationRepository;
import com.museum.notification.domain.service.NotificationSender;
import com.museum.notification.domain.service.NotificationSenderFactory;
import com.museum.notification.domain.service.NotificationService;
import com.museum.notification.infrastructure.mapper.NotificationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notifications;
    private final NotificationSenderFactory senderFactory;
    private final NotificationMapper mapper;
    private final NotificationProperties props;

    public NotificationServiceImpl(NotificationRepository notifications,
                                   NotificationSenderFactory senderFactory,
                                   NotificationMapper mapper,
                                   NotificationProperties props) {
        this.notifications = notifications;
        this.senderFactory = senderFactory;
        this.mapper = mapper;
        this.props = props;
    }

    @Override
    @Transactional
    public List<NotificationDto> dispatchBulk(List<NotificationRequestDto> requests) {
        List<NotificationDto> persisted = new ArrayList<>(requests.size());
        for (NotificationRequestDto req : requests) {
            Notification n = Notification.createPending(
                    req.recipientUserId(),
                    req.recipientEmail(),
                    req.recipientPhone(),
                    req.channel(),
                    req.subject(),
                    req.message());
            Notification saved = notifications.save(n);
            persisted.add(mapper.toDto(saved));
            // Async fire-and-forget. Failures are caught in attemptDelivery and the
            // retry job picks them up — no exception propagates back to the caller.
            attemptDelivery(saved.getId());
        }
        return persisted;
    }

    @Async
    public void attemptDelivery(UUID notificationId) {
        try {
            send(notificationId);
        } catch (Exception e) {
            log.warn("Notification {} delivery failed: {}", notificationId, e.getMessage());
        }
    }

    @Transactional
    protected void send(UUID notificationId) {
        Notification n = notifications.findById(notificationId)
                .orElseThrow(() -> new NoSuchElementException("Notification not found: " + notificationId));
        try {
            NotificationSender sender = senderFactory.getSender(n.getChannel());
            sender.send(n);
            n.markSent();
        } catch (RuntimeException e) {
            log.warn("Send failed for {} (channel={}): {}", n.getId(), n.getChannel(), e.getMessage());
            n.markFailed();
        }
        notifications.save(n);
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationDto getById(UUID id) {
        return notifications.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new NoSuchElementException("Notification not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> listAll() {
        return notifications.findAll().stream().map(mapper::toDto).toList();
    }

    /** Picks up failed/retrying notifications and tries again until max-retries is hit. */
    @Scheduled(fixedDelayString = "${museum.notification.retry-interval-ms}")
    @Transactional
    public void retryFailed() {
        List<Notification> retryable = notifications.findRetryable(props.maxRetries());
        if (retryable.isEmpty()) return;
        log.info("Retrying {} failed notification(s)", retryable.size());
        for (Notification n : retryable) {
            n.markRetrying();
            notifications.save(n);
            attemptDelivery(n.getId());
        }
    }
}
