package com.revature.fitness.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revature.fitness.dto.ChangePasswordRequest;
import com.revature.fitness.dto.UpdateProfileRequest;
import com.revature.fitness.exception.DuplicateResourceException;
import com.revature.fitness.exception.InvalidCredentialsException;
import com.revature.fitness.model.User;
import com.revature.fitness.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private CurrentUserService currentUserService;
    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("alice");
        user.setEmail("alice@example.com");
        user.setPasswordHash("old-hash");
        when(currentUserService.getCurrentUser()).thenReturn(user);
    }

    @Test
    void updateProfileRejectsUsernameTakenByAnotherUser() {
        when(userRepository.existsByUsernameIgnoreCaseAndIdNot("bob", 1L)).thenReturn(true);

        assertThatThrownBy(() -> userService.updateCurrentProfile(new UpdateProfileRequest("bob", "alice@example.com")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateProfileSavesNewValues() {
        when(userRepository.save(user)).thenReturn(user);

        var response = userService.updateCurrentProfile(new UpdateProfileRequest("alice2", "New@Example.com"));

        assertThat(response.username()).isEqualTo("alice2");
        assertThat(response.email()).isEqualTo("new@example.com");
    }

    @Test
    void changePasswordRequiresCurrentPassword() {
        when(passwordEncoder.matches("wrong", "old-hash")).thenReturn(false);

        assertThatThrownBy(() -> userService.changePassword(new ChangePasswordRequest("wrong", "newpass123")))
                .isInstanceOf(InvalidCredentialsException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void changePasswordStoresNewHash() {
        when(passwordEncoder.matches("oldpass123", "old-hash")).thenReturn(true);
        when(passwordEncoder.encode("newpass123")).thenReturn("new-hash");

        userService.changePassword(new ChangePasswordRequest("oldpass123", "newpass123"));

        assertThat(user.getPasswordHash()).isEqualTo("new-hash");
        verify(userRepository).save(user);
    }
}
