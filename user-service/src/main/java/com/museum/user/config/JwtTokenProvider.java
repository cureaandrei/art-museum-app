package com.museum.user.config;

import com.museum.user.domain.model.AuthToken;
import com.museum.user.domain.model.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtTokenProvider {

    private final JwtProperties props;
    private final SecretKey signingKey;

    public JwtTokenProvider(JwtProperties props) {
        this.props = props;
        byte[] keyBytes = decodeSecret(props.secret());
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    private static byte[] decodeSecret(String raw) {
        try {
            byte[] decoded = Base64.getDecoder().decode(raw);
            if (decoded.length >= 32) return decoded;
        } catch (IllegalArgumentException ignored) {
            // not base64 — fall through to raw bytes
        }
        byte[] raw32 = raw.getBytes(StandardCharsets.UTF_8);
        if (raw32.length < 32) {
            throw new IllegalStateException("museum.jwt.secret must decode to >= 32 bytes for HS256");
        }
        return raw32;
    }

    public AuthToken issueAccessToken(UUID userId, String username, UserRole role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(props.accessTokenTtlSeconds());
        String token = Jwts.builder()
                .issuer(props.issuer())
                .subject(userId.toString())
                .claim("username", username)
                .claim("role", role.name())
                .claim("type", "ACCESS")
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        return new AuthToken(token, userId, role, now, exp);
    }

    public AuthToken issueRefreshToken(UUID userId, UserRole role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(props.refreshTokenTtlSeconds());
        String token = Jwts.builder()
                .issuer(props.issuer())
                .subject(userId.toString())
                .claim("type", "REFRESH")
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        return new AuthToken(token, userId, role, now, exp);
    }

    public ParsedToken parse(String token) {
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(props.issuer())
                    .build()
                    .parseSignedClaims(token);
            Claims c = jws.getPayload();
            UUID userId = UUID.fromString(c.getSubject());
            String type = c.get("type", String.class);
            String username = c.get("username", String.class);
            String roleStr = c.get("role", String.class);
            UserRole role = roleStr == null ? null : UserRole.valueOf(roleStr);
            return new ParsedToken(userId, username, role, type, c.getExpiration().toInstant());
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidTokenException("Invalid or expired token: " + e.getMessage(), e);
        }
    }

    public long accessTokenTtlSeconds() { return props.accessTokenTtlSeconds(); }
    public long refreshTokenTtlSeconds() { return props.refreshTokenTtlSeconds(); }

    public record ParsedToken(UUID userId, String username, UserRole role,
                              String type, Instant expiresAt) {}

    public static class InvalidTokenException extends RuntimeException {
        public InvalidTokenException(String msg, Throwable cause) { super(msg, cause); }
    }
}
