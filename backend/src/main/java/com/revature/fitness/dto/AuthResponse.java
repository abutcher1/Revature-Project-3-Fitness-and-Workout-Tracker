package com.revature.fitness.dto;

import java.time.Instant;

/** Returned on login/register. The client sends {@code token} as "Authorization: Bearer <token>". */
public record AuthResponse(String token, Instant expiresAt, UserResponse user) {
}
