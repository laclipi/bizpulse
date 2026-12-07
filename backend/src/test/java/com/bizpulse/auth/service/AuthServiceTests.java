
package com.bizpulse.auth.service;

import com.bizpulse.auth.security.JwtService;
import com.bizpulse.user.User;
import com.bizpulse.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                passwordEncoder,
                jwtService,
                900000L);

        user = new User(
                "BizPulse Test",
                "test@bizpulse.local",
                "encoded-password");
    }

    @Test
    void shouldLoginSuccessfully() {
        when(userRepository.findByEmail("test@bizpulse.local"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("TestPassword123", "encoded-password"))
                .thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("jwt-test-token");

        AuthResult result = authService.login(
                "test@bizpulse.local",
                "TestPassword123");

        assertEquals(user, result.user());
        assertEquals("jwt-test-token", result.accessToken());
        assertEquals(900L, result.expiresIn());

        verify(jwtService).generateToken(user);
    }

    @Test
    void shouldRejectIncorrectPassword() {
        when(userRepository.findByEmail("test@bizpulse.local"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("WrongPassword", "encoded-password"))
                .thenReturn(false);

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(
                        "test@bizpulse.local",
                        "WrongPassword"));

        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void shouldRejectUnknownEmail() {
        when(userRepository.findByEmail("unknown@bizpulse.local"))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(
                        "unknown@bizpulse.local",
                        "AnyPassword123"));

        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtService, never()).generateToken(any());
    }
}
