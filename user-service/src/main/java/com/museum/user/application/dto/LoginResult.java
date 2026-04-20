package com.museum.user.application.dto;

import com.museum.user.domain.model.UserRole;

import java.util.UUID;

public record LoginResult(
        String accessToken,
        String refreshToken,
        long accessTokenExpiresInSeconds,
        UUID userId,
        String username,
        UserRole role) {
}
