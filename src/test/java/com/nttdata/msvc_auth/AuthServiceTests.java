package com.nttdata.msvc_auth.service;

import com.nttdata.msvc_auth.dto.JwtResponse;
import com.nttdata.msvc_auth.dto.LoginRequest;
import com.nttdata.msvc_auth.dto.RegisterRequest;
import com.nttdata.msvc_auth.exception.InvalidCredentialsException;
import com.nttdata.msvc_auth.exception.UserAlreadyExistsException;
import com.nttdata.msvc_auth.model.User;
import com.nttdata.msvc_auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserService userService;

    @InjectMocks
    private AuthService authService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id("1")
                .username("testuser")
                .email("test@example.com")
                .passwordHash("hashedPassword")
                .role("USER")
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testRegisterSuccess() {
        RegisterRequest registerRequest = new RegisterRequest("newuser", "new@example.com", "password", "USER");

        when(userService.userExists("newuser")).thenReturn(false);
        when(userService.emailExists("new@example.com")).thenReturn(false);

        authService.register(registerRequest);

        verify(userService, times(1)).createUser("newuser", "new@example.com", "password", "USER");
    }

    @Test
    void testRegisterUserAlreadyExists() {
        RegisterRequest registerRequest = new RegisterRequest("testuser", "test@example.com", "password", "USER");

        when(userService.userExists("testuser")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> authService.register(registerRequest));
    }

    @Test
    void testLoginSuccess() {
        LoginRequest loginRequest = new LoginRequest("testuser", "password");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("password", "hashedPassword")).thenReturn(true);
        when(jwtService.generateToken("1", "testuser", "test@example.com", "USER")).thenReturn("jwtToken");
        when(jwtService.getExpirationTime()).thenReturn(86400000L);

        JwtResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("jwtToken", response.getToken());
        assertEquals("testuser", response.getUsername());
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    void testLoginInvalidCredentials() {
        LoginRequest loginRequest = new LoginRequest("testuser", "wrongPassword");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login(loginRequest));
    }

    @Test
    void testValidateToken() {
        when(jwtService.validateToken("validToken")).thenReturn(true);

        boolean isValid = authService.validateToken("validToken");

        assertTrue(isValid);
        verify(jwtService, times(1)).validateToken("validToken");
    }
}

