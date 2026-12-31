package com.revature.fitness.service;

import com.revature.fitness.exception.InvalidCredentialsException;
import com.revature.fitness.model.User;
import com.revature.fitness.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

/**
 * Looks up the logged-in user for the current request.
 *
 * <p>Use this in feature services for ownership checks, e.g.
 * {@code workoutRepository.findByIdAndOwnerId(id, currentUserService.getCurrentUserId())}.
 */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** The current user's id, read from the token without a database query. */
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new InvalidCredentialsException("Not authenticated");
        }
        return Long.valueOf(jwt.getSubject());
    }

    /** The current user entity, e.g. to set as the owner of a new record. */
    public User getCurrentUser() {
        Long id = getCurrentUserId();
        // A valid token for a deleted account is treated as logged out.
        return userRepository.findById(id)
                .orElseThrow(() -> new InvalidCredentialsException("Account no longer exists"));
    }
}
