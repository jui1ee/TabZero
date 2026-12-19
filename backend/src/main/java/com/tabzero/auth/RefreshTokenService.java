package com.tabzero.auth;

import com.tabzero.common.error.ApiException;
import com.tabzero.config.JwtProperties;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Issues, rotates and revokes opaque refresh tokens. Only hashes are stored. */
@Service
public class RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();

    private final RefreshTokenRepository repository;
    private final JwtProperties jwtProperties;

    public RefreshTokenService(RefreshTokenRepository repository, JwtProperties jwtProperties) {
        this.repository = repository;
        this.jwtProperties = jwtProperties;
    }

    /** The opaque token handed to the client (never stored) plus its persisted record. */
    public record Issued(String rawToken, RefreshToken entity) {
    }

    @Transactional
    public Issued issue(UUID userId, String userAgent) {
        String raw = generateRawToken();
        Instant expiry = Instant.now().plus(jwtProperties.getRefreshTokenTtl());
        RefreshToken token = new RefreshToken(userId, hash(raw), expiry, truncate(userAgent));
        repository.save(token);
        return new Issued(raw, token);
    }

    /** Validates a presented refresh token, revokes it, and issues a fresh rotated token. */
    @Transactional
    public Issued rotate(String rawToken, String userAgent) {
        RefreshToken existing = repository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));

        Instant now = Instant.now();
        if (!existing.isActive(now)) {
            // Re-use of a revoked token may indicate theft: revoke the whole family.
            repository.revokeAllForUser(existing.getUserId(), now);
            throw ApiException.unauthorized("Refresh token is no longer valid");
        }

        existing.revoke(now);
        Issued issued = issue(existing.getUserId(), userAgent);
        issued.entity().setRotatedFrom(existing.getId());
        return issued;
    }

    @Transactional
    public void revoke(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        repository.findByTokenHash(hash(rawToken)).ifPresent(t -> {
            if (t.getRevokedAt() == null) {
                t.revoke(Instant.now());
            }
        });
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        repository.revokeAllForUser(userId, Instant.now());
    }

    private static String generateRawToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return B64.encodeToString(bytes);
    }

    private static String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] out = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(out);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static String truncate(String value) {
        if (value == null) {
            return null;
        }
        return value.length() > 255 ? value.substring(0, 255) : value;
    }
}
