package com.museum.user.infrastructure.persistence;

import com.museum.user.domain.repository.RefreshTokenRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RefreshTokenRepositoryAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpa;

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    @Transactional
    public void save(UUID userId, String token, Instant issuedAt, Instant expiresAt) {
        RefreshTokenJpaEntity entity = new RefreshTokenJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setUserId(userId);
        entity.setToken(token);
        entity.setIssuedAt(issuedAt);
        entity.setExpiresAt(expiresAt);
        entity.setRevoked(false);
        jpa.save(entity);
    }

    @Override
    public Optional<StoredRefreshToken> find(String token) {
        return jpa.findByToken(token).map(e -> new StoredRefreshToken(
                e.getId(), e.getUserId(), e.getToken(),
                e.getIssuedAt(), e.getExpiresAt(), e.isRevoked()));
    }

    @Override
    @Transactional
    public void revoke(String token) {
        jpa.revokeByToken(token);
    }

    @Override
    @Transactional
    public void revokeAllForUser(UUID userId) {
        jpa.revokeAllForUser(userId);
    }

    @Override
    @Transactional
    public int deleteExpiredBefore(Instant cutoff) {
        return jpa.deleteExpiredBefore(cutoff);
    }
}
