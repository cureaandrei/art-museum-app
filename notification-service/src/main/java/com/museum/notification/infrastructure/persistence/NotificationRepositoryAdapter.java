package com.museum.notification.infrastructure.persistence;

import com.museum.notification.domain.model.Notification;
import com.museum.notification.domain.model.NotificationStatus;
import com.museum.notification.domain.repository.NotificationRepository;
import com.museum.notification.infrastructure.mapper.NotificationMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class NotificationRepositoryAdapter implements NotificationRepository {

    private final NotificationJpaRepository jpa;
    private final NotificationMapper mapper;

    public NotificationRepositoryAdapter(NotificationJpaRepository jpa, NotificationMapper mapper) {
        this.jpa = jpa;
        this.mapper = mapper;
    }

    @Override
    public Notification save(Notification n) {
        return mapper.toDomain(jpa.save(mapper.toJpa(n)));
    }

    @Override
    public Optional<Notification> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Notification> findByStatus(NotificationStatus status) {
        return jpa.findByStatus(status).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Notification> findRetryable(int maxRetries) {
        return jpa.findRetryable(maxRetries).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Notification> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }
}
