package com.tabzero.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Access-token signing configuration bound from {@code tabzero.security.jwt.*}. */
@ConfigurationProperties(prefix = "tabzero.security.jwt")
public class JwtProperties {

    /** HMAC signing secret (>= 32 bytes). */
    private String secret;

    private String issuer = "tabzero";

    private Duration accessTokenTtl = Duration.ofMinutes(15);

    private Duration refreshTokenTtl = Duration.ofDays(30);

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getIssuer() {
        return issuer;
    }

    public void setIssuer(String issuer) {
        this.issuer = issuer;
    }

    public Duration getAccessTokenTtl() {
        return accessTokenTtl;
    }

    public void setAccessTokenTtl(Duration accessTokenTtl) {
        this.accessTokenTtl = accessTokenTtl;
    }

    public Duration getRefreshTokenTtl() {
        return refreshTokenTtl;
    }

    public void setRefreshTokenTtl(Duration refreshTokenTtl) {
        this.refreshTokenTtl = refreshTokenTtl;
    }
}
