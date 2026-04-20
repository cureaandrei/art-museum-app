package com.museum.user.infrastructure.persistence;

import com.museum.user.domain.repository.AuditLogRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public class AuditLogRepositoryAdapter implements AuditLogRepository {

    private final AuditLogJpaRepository jpa;

    public AuditLogRepositoryAdapter(AuditLogJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void record(UUID userId, String action, UUID performedBy, Instant performedAt) {
        AuditLogJpaEntity entity = new AuditLogJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setUserId(userId);
        entity.setAction(action);
        entity.setPerformedBy(performedBy);
        entity.setPerformedAt(performedAt);
        jpa.save(entity);
    }
}
