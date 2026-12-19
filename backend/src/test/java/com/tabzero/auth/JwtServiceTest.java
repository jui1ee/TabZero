package com.tabzero.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tabzero.common.error.ApiException;
import com.tabzero.config.JwtProperties;
import io.jsonwebtoken.Claims;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService service(String secret, String issuer) {
        JwtProperties props = new JwtProperties();
        props.setSecret(secret);
        props.setIssuer(issuer);
        props.setAccessTokenTtl(Duration.ofMinutes(15));
        return new JwtService(props);
    }

    private static final String SECRET = "unit-test-secret-key-that-is-long-enough-123456";

    @Test
    void generatesAndParsesToken() {
        JwtService jwt = service(SECRET, "tabzero");
        UUID id = UUID.randomUUID();

        String token = jwt.generateAccessToken(id, "user@example.com");
        Claims claims = jwt.parse(token);

        assertThat(claims.getSubject()).isEqualTo(id.toString());
        assertThat(claims.get("email", String.class)).isEqualTo("user@example.com");
        assertThat(claims.getIssuer()).isEqualTo("tabzero");
    }

    @Test
    void rejectsTamperedToken() {
        JwtService jwt = service(SECRET, "tabzero");
        String token = jwt.generateAccessToken(UUID.randomUUID(), "u@e.com");
        String tampered = token.substring(0, token.length() - 3) + "abc";

        assertThatThrownBy(() -> jwt.parse(tampered)).isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsTokenSignedWithDifferentSecret() {
        String token = service(SECRET, "tabzero")
                .generateAccessToken(UUID.randomUUID(), "u@e.com");
        JwtService other = service("another-secret-key-that-is-also-32-bytes-xx", "tabzero");

        assertThatThrownBy(() -> other.parse(token)).isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsWrongIssuer() {
        String token = service(SECRET, "tabzero")
                .generateAccessToken(UUID.randomUUID(), "u@e.com");
        JwtService wrongIssuer = service(SECRET, "someone-else");

        assertThatThrownBy(() -> wrongIssuer.parse(token)).isInstanceOf(ApiException.class);
    }

    @Test
    void rejectsShortSecretAtConstruction() {
        assertThatThrownBy(() -> service("too-short", "tabzero"))
                .isInstanceOf(IllegalStateException.class);
    }
}
