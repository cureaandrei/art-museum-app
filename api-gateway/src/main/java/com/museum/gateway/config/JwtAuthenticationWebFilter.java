package com.museum.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/**
 * Parses the Bearer token, validates it, and pushes the authentication
 * into the reactive security context. Invalid tokens are silently dropped —
 * the SecurityWebFilterChain decides whether the route demands auth.
 */
@Component
public class JwtAuthenticationWebFilter implements WebFilter, Ordered {

    private static final String BEARER_PREFIX = "Bearer ";

    private final SecretKey signingKey;
    private final String expectedIssuer;

    public JwtAuthenticationWebFilter(JwtProperties props) {
        this.signingKey = Keys.hmacShaKeyFor(decodeSecret(props.secret()));
        this.expectedIssuer = props.issuer();
    }

    private static byte[] decodeSecret(String raw) {
        try {
            byte[] decoded = Base64.getDecoder().decode(raw);
            if (decoded.length >= 32) return decoded;
        } catch (IllegalArgumentException ignored) {}
        byte[] bytes = raw.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("museum.jwt.secret must decode to >= 32 bytes for HS256");
        }
        return bytes;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String header = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER_PREFIX)) {
            return chain.filter(exchange);
        }
        String token = header.substring(BEARER_PREFIX.length()).trim();
        try {
            Jws<Claims> jws = Jwts.parser()
                    .verifyWith(signingKey)
                    .requireIssuer(expectedIssuer)
                    .build()
                    .parseSignedClaims(token);
            Claims c = jws.getPayload();
            if (!"ACCESS".equals(c.get("type", String.class))) {
                return chain.filter(exchange);
            }
            String role = c.get("role", String.class);
            if (role == null) return chain.filter(exchange);
            UUID userId = UUID.fromString(c.getSubject());

            var authentication = new UsernamePasswordAuthenticationToken(
                    userId.toString(), null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));

            return chain.filter(exchange)
                    .contextWrite(ReactiveSecurityContextHolder.withSecurityContext(
                            Mono.just(new SecurityContextImpl(authentication))));
        } catch (JwtException | IllegalArgumentException e) {
            return chain.filter(exchange);
        }
    }

    @Override
    public int getOrder() {
        // Run before SecurityWebFilterChain so the context is populated when access rules evaluate.
        return -100;
    }
}
