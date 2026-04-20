package com.nttdata.msvc_auth.service;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class JwtServiceTests {

    @InjectMocks
    private JwtService jwtService;

    private String testSecret = "TestSecretKeyThatIsLongEnoughForHmacSHA512AlgorithmRequirementMustBeAtLeast64CharactersLong12345";
    private long testExpiration = 86400000;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "jwtSecret", testSecret);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", testExpiration);
    }

    @Test
    void testGenerateToken() {
        String token = jwtService.generateToken("userId1", "testuser", "test@example.com", "USER");

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    void testExtractUserId() {
        String token = jwtService.generateToken("userId1", "testuser", "test@example.com", "USER");
        String extractedUserId = jwtService.extractUserId(token);

        assertEquals("userId1", extractedUserId);
    }

    @Test
    void testExtractUsername() {
        String token = jwtService.generateToken("userId1", "testuser", "test@example.com", "USER");
        String extractedUsername = jwtService.extractUsername(token);

        assertEquals("testuser", extractedUsername);
    }

    @Test
    void testExtractEmail() {
        String token = jwtService.generateToken("userId1", "testuser", "test@example.com", "USER");
        String extractedEmail = jwtService.extractEmail(token);

        assertEquals("test@example.com", extractedEmail);
    }

    @Test
    void testExtractRole() {
        String token = jwtService.generateToken("userId1", "testuser", "test@example.com", "ADMIN");
        String extractedRole = jwtService.extractRole(token);

        assertEquals("ADMIN", extractedRole);
    }

    @Test
    void testValidateToken() {
        String token = jwtService.generateToken("userId1", "testuser", "test@example.com", "USER");
        boolean isValid = jwtService.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    void testIsTokenExpired() {
        String token = jwtService.generateToken("userId1", "testuser", "test@example.com", "USER");
        boolean isExpired = jwtService.isTokenExpired(token);

        assertFalse(isExpired);
    }

    @Test
    void testInvalidTokenValidation() {
        String invalidToken = "invalidToken";
        boolean isValid = jwtService.validateToken(invalidToken);

        assertFalse(isValid);
    }
}


