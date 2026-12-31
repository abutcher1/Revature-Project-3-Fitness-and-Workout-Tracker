package com.revature.fitness.dto;

import com.revature.fitness.model.User;
import java.time.Instant;

/** Public view of a user. Never includes the password hash. */
public record UserResponse(Long id, String username, String email, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getCreatedAt());
    }
}
