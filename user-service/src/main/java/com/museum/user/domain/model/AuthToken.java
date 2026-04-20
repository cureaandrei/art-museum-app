
package com.museum.user.domain.model;

import java.time.Instant;
import java.util.UUID;

public record AuthToken(
        String token,
        UUID userId,
        UserRole role,
        Instant issuedAt,
        Instant expiresAt) {
}
