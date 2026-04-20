package com.museum.notification.infrastructure.persistence;

import com.museum.notification.domain.model.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationJpaEntity, UUID> {

    List<NotificationJpaEntity> findByStatus(NotificationStatus status);

    @Query("""
            SELECT n FROM NotificationJpaEntity n
            WHERE n.status IN ('FAILED', 'RETRYING')
              AND n.retryCount < :maxRetries
            ORDER BY n.createdAt ASC
            """)
    List<NotificationJpaEntity> findRetryable(@Param("maxRetries") int maxRetries);
}
