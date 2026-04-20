package com.museum.user.application.service;

import com.museum.user.application.dto.LoginResult;
import com.museum.user.config.JwtTokenProvider;
import com.museum.user.domain.model.AuthToken;
import com.museum.user.domain.model.User;
import com.museum.user.domain.repository.RefreshTokenRepository;
import com.museum.user.domain.repository.UserRepository;
import com.museum.user.domain.service.AuthService;
import com.museum.user.presentation.controller.UnauthorizedException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl(UserRepository users,
                           RefreshTokenRepository refreshTokens,
                           JwtTokenProvider tokenProvider,
                           PasswordEncoder passwordEncoder) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public LoginResult login(String username, String rawPassword) {
        User user = users.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (!user.isActive()) {
            throw new UnauthorizedException("Account disabled");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        return issueTokens(user);
    }

    @Override
    @Transactional
    public LoginResult refresh(String refreshToken) {
        JwtTokenProvider.ParsedToken parsed;
        try {
            parsed = tokenProvider.parse(refreshToken);
        } catch (JwtTokenProvider.InvalidTokenException e) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        if (!"REFRESH".equals(parsed.type())) {
            throw new UnauthorizedException("Not a refresh token");
        }
        var stored = refreshTokens.find(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh token not recognized"));
        if (stored.revoked() || stored.expiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Refresh token expired or revoked");
        }
        // Rotate: revoke the presented token and mint a new pair.
        refreshTokens.revoke(refreshToken);
        User user = users.findById(parsed.userId())
                .orElseThrow(() -> new UnauthorizedException("User no longer exists"));
        if (!user.isActive()) {
            throw new UnauthorizedException("Account disabled");
        }
        return issueTokens(user);
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        // Idempotent — silent if the token is unknown.
        refreshTokens.revoke(refreshToken);
    }

    private LoginResult issueTokens(User user) {
        AuthToken access = tokenProvider.issueAccessToken(user.getId(), user.getUsername(), user.getRole());
        AuthToken refresh = tokenProvider.issueRefreshToken(user.getId(), user.getRole());
        refreshTokens.save(user.getId(), refresh.token(), refresh.issuedAt(), refresh.expiresAt());
        return new LoginResult(
                access.token(),
                refresh.token(),
                tokenProvider.accessTokenTtlSeconds(),
                user.getId(),
                user.getUsername(),
                user.getRole());
    }

    /** Hourly purge of expired refresh tokens. */
    @Scheduled(fixedDelay = 3_600_000L, initialDelay = 60_000L)
    @Transactional
    public void purgeExpiredRefreshTokens() {
        refreshTokens.deleteExpiredBefore(Instant.now());
    }
}
