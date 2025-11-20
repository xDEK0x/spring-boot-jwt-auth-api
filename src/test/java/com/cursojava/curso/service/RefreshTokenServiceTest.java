package com.cursojava.curso.service;

import com.cursojava.curso.entity.RefreshToken;
import com.cursojava.curso.entity.Usuario;
import com.cursojava.curso.exception.TokenRefreshException;
import com.cursojava.curso.repository.RefreshTokenRepository;
import com.cursojava.curso.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(refreshTokenService, "refreshTokenDurationMs", 604800000L);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setEmail("test@example.com");
        usuario.setNombre("Test");
    }

    @Test
    void testCreateRefreshToken_Success() {
        // Given
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(i -> i.getArguments()[0]);

        // When
        RefreshToken result = refreshTokenService.createRefreshToken(1L, "192.168.1.1", "Mozilla/5.0");

        // Then
        assertNotNull(result);
        assertNotNull(result.getToken());
        assertEquals(usuario, result.getUsuario());
        assertEquals("192.168.1.1", result.getIpAddress());
        assertFalse(result.isRevoked());
        verify(refreshTokenRepository, times(1)).save(any(RefreshToken.class));
    }

    @Test
    void testCreateRefreshToken_UserNotFound() {
        // Given
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            refreshTokenService.createRefreshToken(999L, "192.168.1.1", "Mozilla/5.0");
        });

        assertEquals("Usuario no encontrado con ID: 999", exception.getMessage());
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void testVerifyExpiration_ValidToken() {
        // Given
        RefreshToken token = RefreshToken.builder()
                .token("valid-token")
                .expiryDate(Instant.now().plusSeconds(3600))
                .revoked(false)
                .build();

        // When
        RefreshToken result = refreshTokenService.verifyExpiration(token);

        // Then
        assertNotNull(result);
        assertEquals(token, result);
    }

    @Test
    void testVerifyExpiration_ExpiredToken() {
        // Given
        RefreshToken token = RefreshToken.builder()
                .token("expired-token")
                .expiryDate(Instant.now().minusSeconds(3600))
                .revoked(false)
                .build();

        // When & Then
        assertThrows(TokenRefreshException.class, () -> {
            refreshTokenService.verifyExpiration(token);
        });

        verify(refreshTokenRepository, times(1)).delete(token);
    }

    @Test
    void testVerifyExpiration_RevokedToken() {
        // Given
        RefreshToken token = RefreshToken.builder()
                .token("revoked-token")
                .expiryDate(Instant.now().plusSeconds(3600))
                .revoked(true)
                .build();

        // When & Then
        TokenRefreshException exception = assertThrows(TokenRefreshException.class, () -> {
            refreshTokenService.verifyExpiration(token);
        });

        assertTrue(exception.getMessage().contains("Token expirado o revocado"));
        verify(refreshTokenRepository, times(1)).delete(token);
    }
}
