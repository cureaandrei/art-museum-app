package com.museum.user.presentation.response;

import com.museum.user.application.dto.LoginResult;
import com.museum.user.domain.model.UserRole;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        String username,
        UserRole role) {

    public static LoginResponse from(LoginResult r) {
        return new LoginResponse(
                r.accessToken(),
                r.refreshToken(),
                "Bearer",
                r.accessTokenExpiresInSeconds(),
                r.userId(),
                r.username(),
                r.role());
    }
}
