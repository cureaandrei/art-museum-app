package com.museum.notification.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Notification {

    private final UUID id;
    private final UUID recipientUserId;
    private final String recipientEmail;
    private final String recipientPhone;
    private final NotificationChannel channel;
    private final String subject;
    private final String message;
    private NotificationStatus status;
    private Instant sentAt;
    private int retryCount;
    private final Instant createdAt;

    public Notification(UUID id, UUID recipientUserId, String recipientEmail,
                        String recipientPhone, NotificationChannel channel,
                        String subject, String message, NotificationStatus status,
                        Instant sentAt, int retryCount, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.recipientUserId = Objects.requireNonNull(recipientUserId, "recipientUserId");
        this.channel = Objects.requireNonNull(channel, "channel");
        this.message = Objects.requireNonNull(message, "message");
        this.status = Objects.requireNonNull(status, "status");
        this.recipientEmail = recipientEmail;
        this.recipientPhone = recipientPhone;
        this.subject = subject;
        this.sentAt = sentAt;
        this.retryCount = retryCount;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        validateRecipient();
    }

    public static Notification createPending(UUID recipientUserId, String recipientEmail,
                                             String recipientPhone, NotificationChannel channel,
                                             String subject, String message) {
        return new Notification(UUID.randomUUID(), recipientUserId, recipientEmail,
                recipientPhone, channel, subject, message,
                NotificationStatus.PENDING, null, 0, Instant.now());
    }

    private void validateRecipient() {
        if (channel == NotificationChannel.EMAIL && (recipientEmail == null || recipientEmail.isBlank())) {
            throw new IllegalArgumentException("EMAIL channel requires recipientEmail");
        }
        if (channel == NotificationChannel.SMS && (recipientPhone == null || recipientPhone.isBlank())) {
            throw new IllegalArgumentException("SMS channel requires recipientPhone");
        }
    }

    public void markSent() {
        this.status = NotificationStatus.SENT;
        this.sentAt = Instant.now();
    }

    public void markFailed() {
        this.status = NotificationStatus.FAILED;
        this.retryCount++;
    }

    public void markRetrying() {
        this.status = NotificationStatus.RETRYING;
    }

    public boolean canRetry(int maxRetries) {
        return this.retryCount < maxRetries
                && (this.status == NotificationStatus.FAILED
                    || this.status == NotificationStatus.RETRYING
                    || this.status == NotificationStatus.PENDING);
    }

    public UUID getId() { return id; }
    public UUID getRecipientUserId() { return recipientUserId; }
    public String getRecipientEmail() { return recipientEmail; }
    public String getRecipientPhone() { return recipientPhone; }
    public NotificationChannel getChannel() { return channel; }
    public String getSubject() { return subject; }
    public String getMessage() { return message; }
    public NotificationStatus getStatus() { return status; }
    public Instant getSentAt() { return sentAt; }
    public int getRetryCount() { return retryCount; }
    public Instant getCreatedAt() { return createdAt; }
}
