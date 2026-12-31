package com.revature.fitness.service;

import com.revature.fitness.dto.ChangePasswordRequest;
import com.revature.fitness.dto.UpdateProfileRequest;
import com.revature.fitness.dto.UserResponse;
import com.revature.fitness.exception.DuplicateResourceException;
import com.revature.fitness.exception.InvalidCredentialsException;
import com.revature.fitness.model.User;
import com.revature.fitness.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Account management for the logged-in user (US-05, US-06). */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       CurrentUserService currentUserService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentProfile() {
        return UserResponse.from(currentUserService.getCurrentUser());
    }

    @Transactional
    public UserResponse updateCurrentProfile(UpdateProfileRequest request) {
        User user = currentUserService.getCurrentUser();
        String username = request.username().trim();
        String email = Emails.normalize(request.email());
        if (userRepository.existsByUsernameIgnoreCaseAndIdNot(username, user.getId())) {
            throw new DuplicateResourceException("Username is already taken");
        }
        if (email != null && userRepository.existsByEmailIgnoreCaseAndIdNot(email, user.getId())) {
            throw new DuplicateResourceException("Email is already registered");
        }
        user.setUsername(username);
        user.setEmail(email);
        return UserResponse.from(userRepository.save(user));
    }

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = currentUserService.getCurrentUser();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }
}
