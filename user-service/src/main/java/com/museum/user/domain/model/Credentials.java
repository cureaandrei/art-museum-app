package com.museum.user.domain.model;

import java.time.Instant;
import java.util.Objects;

public record Credentials(String username, String passwordHash, Instant lastChangedAt) {
    public Credentials {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(passwordHash, "passwordHash");
    }
}
