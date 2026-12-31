package com.revature.fitness.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.revature.fitness.dto.AuthResponse;
import com.revature.fitness.dto.LoginRequest;
import com.revature.fitness.dto.RegisterRequest;
import com.revature.fitness.exception.DuplicateResourceException;
import com.revature.fitness.exception.InvalidCredentialsException;
import com.revature.fitness.model.User;
import com.revature.fitness.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenService tokenService;
    @InjectMocks
    private AuthService authService;

    @Test
    void registerStoresHashedPasswordAndNormalizedEmail() {
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        AuthResponse expected = new AuthResponse("token", null, null);
        when(tokenService.issueToken(any(User.class))).thenReturn(expected);

        AuthResponse response = authService.register(new RegisterRequest("alice", " Alice@Example.com ", "secret123"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("hashed");
        assertThat(saved.getValue().getEmail()).isEqualTo("alice@example.com");
        assertThat(response).isSameAs(expected);
    }

    @Test
    void registerWithoutEmailStoresNullAndSkipsEmailCheck() {
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.register(new RegisterRequest("alice", "  ", "secret123"));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(saved.getValue().getEmail()).isNull();
        verify(userRepository, never()).existsByEmailIgnoreCase(any());
    }

    @Test
    void registerRejectsTakenUsername() {
        when(userRepository.existsByUsernameIgnoreCase("alice")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("alice", "a@example.com", "secret123")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerRejectsTakenEmail() {
        when(userRepository.existsByEmailIgnoreCase("a@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("alice", "a@example.com", "secret123")))
                .isInstanceOf(DuplicateResourceException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginRejectsWrongPassword() {
        User user = new User();
        user.setPasswordHash("hashed");
        when(userRepository.findByUsernameIgnoreCase("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("alice", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage(AuthService.BAD_CREDENTIALS);
    }

    @Test
    void loginRejectsUnknownUserWithSameMessage() {
        when(userRepository.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ghost", "whatever")))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage(AuthService.BAD_CREDENTIALS);
    }

    @Test
    void loginIssuesTokenForCorrectPassword() {
        User user = new User();
        user.setPasswordHash("hashed");
        when(userRepository.findByUsernameIgnoreCase("alice")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed")).thenReturn(true);
        AuthResponse expected = new AuthResponse("token", null, null);
        when(tokenService.issueToken(user)).thenReturn(expected);

        assertThat(authService.login(new LoginRequest("alice", "secret123"))).isSameAs(expected);
    }
}
