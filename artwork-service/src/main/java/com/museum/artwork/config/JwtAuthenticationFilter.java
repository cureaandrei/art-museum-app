package com.museum.artwork.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";

    private final SecretKey signingKey;
    private final String expectedIssuer;

    public JwtAuthenticationFilter(JwtProperties props) {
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
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith(BEARER_PREFIX)) {
            String token = header.substring(BEARER_PREFIX.length()).trim();
            try {
                Jws<Claims> jws = Jwts.parser()
                        .verifyWith(signingKey)
                        .requireIssuer(expectedIssuer)
                        .build()
                        .parseSignedClaims(token);
                Claims c = jws.getPayload();
                if ("ACCESS".equals(c.get("type", String.class))) {
                    UUID userId = UUID.fromString(c.getSubject());
                    String role = c.get("role", String.class);
                    if (role != null) {
                        var auth = new UsernamePasswordAuthenticationToken(
                                userId, null,
                                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (JwtException | IllegalArgumentException ignored) {
                // anonymous; route rules will handle auth requirements
            }
        }
        chain.doFilter(request, response);
    }
}
