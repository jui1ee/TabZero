package com.tabzero.auth;

import com.tabzero.config.CookieProperties;
import com.tabzero.config.JwtProperties;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/** Builds the HttpOnly refresh-token cookie (and its clearing counterpart). */
@Component
public class RefreshCookieFactory {

    public static final String COOKIE_NAME = "refresh_token";
    private static final String COOKIE_PATH = "/api/v1/auth";

    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;

    public RefreshCookieFactory(CookieProperties cookieProperties, JwtProperties jwtProperties) {
        this.cookieProperties = cookieProperties;
        this.jwtProperties = jwtProperties;
    }

    public ResponseCookie build(String rawToken) {
        return base(rawToken)
                .maxAge(jwtProperties.getRefreshTokenTtl())
                .build();
    }

    public ResponseCookie clear() {
        return base("").maxAge(0).build();
    }

    private ResponseCookie.ResponseCookieBuilder base(String value) {
        ResponseCookie.ResponseCookieBuilder builder = ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)
                .secure(cookieProperties.isSecure())
                .sameSite(cookieProperties.getSameSite())
                .path(COOKIE_PATH);
        if (StringUtils.hasText(cookieProperties.getDomain())) {
            builder.domain(cookieProperties.getDomain());
        }
        return builder;
    }
}
