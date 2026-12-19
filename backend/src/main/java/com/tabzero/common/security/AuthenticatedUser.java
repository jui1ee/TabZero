package com.tabzero.common.security;

import java.util.UUID;

/**
 * Principal placed in the security context for an authenticated request.
 * The id is derived solely from the validated access token, never from client input.
 */
public record AuthenticatedUser(UUID id, String email) {
}
