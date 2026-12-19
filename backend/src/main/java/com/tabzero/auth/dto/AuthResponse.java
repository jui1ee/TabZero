package com.tabzero.auth.dto;

import com.tabzero.user.UserResponse;

/** Returned on register/login/refresh. The refresh token travels in an HttpOnly cookie. */
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserResponse user) {

    public static AuthResponse of(String accessToken, long expiresInSeconds, UserResponse user) {
        return new AuthResponse(accessToken, "Bearer", expiresInSeconds, user);
    }
}
