package com.cursojava.curso.controllers;

import com.cursojava.curso.entity.RefreshToken;
import com.cursojava.curso.entity.Usuario;
import com.cursojava.curso.repository.UsuarioRepository;
import com.cursojava.curso.service.RefreshTokenService;
import com.cursojava.curso.utils.JWTUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@SuppressWarnings("removal")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioRepository usuarioRepository;

    @MockBean
    private RefreshTokenService refreshTokenService;

    @MockBean
    private JWTUtil jwtUtil;

    @MockBean
    private PasswordEncoder passwordEncoder; // Inyectar y mockear el PasswordEncoder

    private Usuario testUser;
    private RefreshToken testRefreshToken;

    @BeforeEach
    void setUp() {
        testUser = new Usuario();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setPassword("hashedPassword123"); // Simular una contraseña ya hasheada

        testRefreshToken = RefreshToken.builder()
                .id(1L)
                .token("test-refresh-token-uuid")
                .usuario(testUser)
                .expiryDate(Instant.now().plusSeconds(604800))
                .createdAt(Instant.now())
                .revoked(false)
                .build();
    }

    @Test
    void testLogin_Success() throws Exception {
        // Given
        // 1. Simular que el repositorio encuentra al usuario por email
        when(usuarioRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // 2. Simular que el PasswordEncoder confirma que las contraseñas coinciden
        when(passwordEncoder.matches("password123", "hashedPassword123")).thenReturn(true);

        // 3. Simular la creación de tokens
        when(jwtUtil.create("1", "test@example.com")).thenReturn("mocked-jwt-token-12345");
        when(refreshTokenService.createRefreshToken(eq(1L), any(), any())).thenReturn(testRefreshToken);

        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", "test@example.com");
        credentials.put("password", "password123");

        // When & Then
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mocked-jwt-token-12345"))
                .andExpect(jsonPath("$.refreshToken").value("test-refresh-token-uuid"))
                .andExpect(jsonPath("$.username").value("test@example.com"))
                .andExpect(jsonPath("$.message").value("Login successful"));
    }

    @Test
    void testLogin_UserNotFound() throws Exception {
        // Given
        // Simular que el repositorio NO encuentra al usuario
        when(usuarioRepository.findByEmail("wrong@example.com")).thenReturn(Optional.empty());

        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", "wrong@example.com");
        credentials.put("password", "somepassword");

        // When & Then
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email o contraseña incorrectos"));
    }

    @Test
    void testLogin_WrongPassword() throws Exception {
        // Given
        // 1. Simular que el repositorio SÍ encuentra al usuario
        when(usuarioRepository.findByEmail("test@example.com")).thenReturn(Optional.of(testUser));

        // 2. Simular que el PasswordEncoder dice que las contraseñas NO coinciden
        when(passwordEncoder.matches("wrongpassword", "hashedPassword123")).thenReturn(false);

        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", "test@example.com");
        credentials.put("password", "wrongpassword");

        // When & Then
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Email o contraseña incorrectos"));
    }

    @Test
    void testLogin_MissingEmail() throws Exception {
        // Given
        Map<String, String> credentials = new HashMap<>();
        credentials.put("email", "");
        credentials.put("password", "password123");

        // When & Then
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(credentials)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email y contraseña son obligatorios"));
    }
}
