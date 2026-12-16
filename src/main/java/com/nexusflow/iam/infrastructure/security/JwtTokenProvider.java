package com.nexusflow.iam.infrastructure.security;

import com.nexusflow.iam.application.port.out.TokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtTokenProvider implements TokenProvider {

    private final SecretKey signingKey;
    private final Duration expiration;

    public JwtTokenProvider(JwtProperties properties) {
        if (properties.secret() == null || properties.secret().isBlank()) {
            throw new IllegalStateException("JWT secret must be configured");
        }

        try {
            byte[] keyBytes = Decoders.BASE64.decode(properties.secret());
            this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "JWT secret must be a valid Base64-encoded key",
                    exception);
        }

        this.expiration = properties.expiration();

        if (expiration == null || expiration.isZero() || expiration.isNegative()) {
            throw new IllegalArgumentException(
                    "JWT expiration must be positive");
        }
    }

    @Override
    public String generateAccessToken(UUID userId, UUID companyId) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(expiration);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("companyId", companyId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey)
                .compact();
    }

    @Override
    public boolean isTokenValid(String token) {
        return extractIdentity(token).isPresent();
    }

    public Optional<JwtIdentity> extractIdentity(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            UUID userId = UUID.fromString(claims.getSubject());
            UUID companyId = UUID.fromString(
                    claims.get("companyId", String.class));

            return Optional.of(new JwtIdentity(userId, companyId));

        } catch (JwtException | IllegalArgumentException exception) {
            return Optional.empty();
        }
    }

    @Override
    public Duration getExpiration() {
        return expiration;
    }
}