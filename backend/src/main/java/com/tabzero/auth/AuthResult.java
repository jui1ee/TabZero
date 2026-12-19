package com.tabzero.auth;

import com.tabzero.user.UserResponse;

/**
 * Result of an authentication operation. The access token and user are returned
 * in the response body; the raw refresh token is set as an HttpOnly cookie by the controller.
 */
public record AuthResult(
        String accessToken,
        long accessTokenTtlSeconds,
        String rawRefreshToken,
        UserResponse user) {
}
