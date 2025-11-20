package com.cursojava.curso.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JWTUtilTest {

    private JWTUtil jwtUtil;

    // Valores de prueba para el constructor
    private static final String TEST_KEY = "dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtdG9rZW4tdGVzdGluZw==";
    private static final String TEST_ISSUER = "TestApp";
    private static final long TEST_TTL_MILLIS = 3600000L;

    @BeforeEach
    void setUp() {
        // 🟢 SOLUCIÓN: Instanciar JWTUtil pasando los valores de prueba al constructor.
        // Esto asume que has implementado el constructor en JWTUtil:
        // public JWTUtil(String key, String issuer, long ttlMillis) { ... }
        jwtUtil = new JWTUtil(TEST_KEY, TEST_ISSUER, TEST_TTL_MILLIS);
    }

    @Test
    void testCreateToken_Success() {
        // ... (El resto de los tests quedan igual)
        String token = jwtUtil.create("1", "test@example.com");
        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3);
    }

    @Test
    void testGetValue_ReturnsCorrectEmail() {
        // Given
        String token = jwtUtil.create("1", "test@example.com");

        // When
        String email = jwtUtil.getValue(token);

        // Then
        assertEquals("test@example.com", email);
    }

    @Test
    void testGetKey_ReturnsCorrectUserId() {
        // Given
        String token = jwtUtil.create("123", "user@example.com");

        // When
        String userId = jwtUtil.getKey(token);

        // Then
        assertEquals("123", userId);
    }

    @Test
    void testIsValid_WithValidToken() {
        // Given
        String token = jwtUtil.create("1", "test@example.com");

        // When
        boolean isValid = jwtUtil.isValid(token);

        // Then
        assertTrue(isValid);
    }

    @Test
    void testIsValid_WithInvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";

        // When
        boolean isValid = jwtUtil.isValid(invalidToken);

        // Then
        assertFalse(isValid);
    }

    @Test
    void testGetExpiration_ReturnsDateInFuture() {
        // Given
        String token = jwtUtil.create("1", "test@example.com");

        // When
        Date expiration = jwtUtil.getExpiration(token);

        // Then
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void testIsExpired_WithValidToken() {
        // Given
        String token = jwtUtil.create("1", "test@example.com");

        // When
        boolean isExpired = jwtUtil.isExpired(token);

        // Then
        assertFalse(isExpired);
    }
}