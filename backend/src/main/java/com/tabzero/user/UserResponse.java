package com.tabzero.user;

import java.time.Instant;
import java.util.UUID;

/** Public, safe projection of a user account. */
public record UserResponse(
        UUID id,
        String email,
        String displayName,
        String profileImageUrl,
        boolean emailVerified,
        Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getProfileImageUrl(),
                user.getEmailVerifiedAt() != null,
                user.getCreatedAt());
    }
}
