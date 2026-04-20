package com.museum.user.domain.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    void save(UUID userId, String token, Instant issuedAt, Instant expiresAt);
    Optional<StoredRefreshToken> find(String token);
    void revoke(String token);
    void revokeAllForUser(UUID userId);
    int deleteExpiredBefore(Instant cutoff);

    record StoredRefreshToken(UUID id, UUID userId, String token,
                              Instant issuedAt, Instant expiresAt, boolean revoked) {}
}
