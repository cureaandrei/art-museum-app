-- notification_db schema
-- Owned by Notification Service (port 8083)

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE notifications (
    id                UUID PRIMARY KEY,
    recipient_user_id UUID         NOT NULL,
    recipient_email   VARCHAR(255),
    recipient_phone   VARCHAR(30),
    channel           VARCHAR(20)  NOT NULL,
    subject           VARCHAR(300),
    message           TEXT         NOT NULL,
    status            VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    sent_at           TIMESTAMP,
    retry_count       INTEGER      NOT NULL DEFAULT 0,
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT valid_channel CHECK (channel IN ('EMAIL', 'SMS')),
    CONSTRAINT valid_status  CHECK (status  IN ('PENDING', 'SENT', 'FAILED', 'RETRYING')),
    CONSTRAINT email_or_phone_present CHECK (
        (channel = 'EMAIL' AND recipient_email IS NOT NULL) OR
        (channel = 'SMS'   AND recipient_phone IS NOT NULL)
    )
);

CREATE INDEX idx_notifications_user_id    ON notifications (recipient_user_id);
CREATE INDEX idx_notifications_status     ON notifications (status);
CREATE INDEX idx_notifications_created_at ON notifications (created_at);

-- Partial index to make the retry job's scan cheap
CREATE INDEX idx_notifications_retry_pending
    ON notifications (status, retry_count)
    WHERE status IN ('PENDING', 'FAILED', 'RETRYING');
