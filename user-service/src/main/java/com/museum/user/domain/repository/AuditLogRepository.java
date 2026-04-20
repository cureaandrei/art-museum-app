package com.museum.user.domain.repository;

import java.time.Instant;
import java.util.UUID;

public interface AuditLogRepository {
    void record(UUID userId, String action, UUID performedBy, Instant performedAt);
}
