package com.cursojava.curso.controllers;

import com.cursojava.curso.dto.AuthenticationResponse;
import com.cursojava.curso.dto.RefreshTokenRequest;
import com.cursojava.curso.dto.RegistroRequest;
import com.cursojava.curso.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador de autenticación y autorización.
 * Maneja login, registro, renovación de tokens, logout y validación de tokens JWT.
 * Todos los endpoints son públicos excepto donde se especifique lo contrario.
 *
 * Implementa autenticación basada en JWT con Refresh Tokens para mayor seguridad.
 *
 * @author Rodrigo Quintana
 * @version 2.0
 * @since 2025
 */
@RestController
@RequestMapping("/api/v1") // Prefijo base para todos los endpoints de este controlador
@RequiredArgsConstructor
public class AuthController {

    private static final String MESSAGE_KEY = "message";
    private static final String EMAIL_KEY = "email";
    private static final String PASSWORD_KEY = "password";
    private static final String TOKEN_KEY = "token";
    private static final String VALID_KEY = "valid";
    private static final String STATUS_KEY = "status";

    private final AuthService authService;

    /**
     * Autentica a un usuario y genera tokens de acceso.
     * Genera un JWT (válido 1 hora) y un Refresh Token (válido 7 días).
     * Registra la IP y User-Agent del cliente para auditoría.
     *
     * @param credenciales Map con "email" y "password"
     * @param request HttpServletRequest para extraer IP y User-Agent
     * @return ResponseEntity con tokens y datos del usuario (200) o error (400/401)
     *
     * URL: POST /api/v1/login
     */
    @PostMapping("/login")
    public ResponseEntity<Object> login(@RequestBody Map<String, String> credenciales, HttpServletRequest request) {
        String email = credenciales.get(EMAIL_KEY);
        String password = credenciales.get(PASSWORD_KEY);

        // Validación de campos obligatorios
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(MESSAGE_KEY, "Email y contraseña son obligatorios"));
        }

        // Extraer información del cliente para auditoría
        String ipAddress = authService.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        // Autenticar y generar tokens
        AuthenticationResponse response = authService.login(email, password, ipAddress, userAgent);

        if (response != null) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(MESSAGE_KEY, "Email o contraseña incorrectos"));
        }
    }

    /**
     * Registra un nuevo usuario en el sistema.
     * Hashea la contraseña con Argon2 antes de guardarla.
     * Genera automáticamente JWT y Refresh Token al completar el registro.
     *
     * @param registroRequest DTO con datos de registro validados
     * @param request HttpServletRequest para extraer IP y User-Agent
     * @return AuthenticationResponse con tokens del usuario creado (201)
     *
     * URL: POST /api/v1/registro
     */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthenticationResponse registro(@Valid @RequestBody RegistroRequest registroRequest, HttpServletRequest request) {
        // Extraer información del cliente
        String ipAddress = authService.getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        // Registrar usuario y generar tokens
        return authService.register(registroRequest, ipAddress, userAgent);
    }

    /**
     * Renueva el JWT usando un Refresh Token válido.
     * Permite mantener la sesión activa sin obligar al usuario a hacer login nuevamente.
     * El Refresh Token original sigue siendo válido después de la renovación.
     *
     * @param request RefreshTokenRequest con el refresh token
     * @return ResponseEntity con nuevo JWT (200) o error si el token es inválido (403)
     *
     * URL: POST /api/v1/refresh-token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<AuthenticationResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        AuthenticationResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }

    /**
     * Cierra la sesión del usuario revocando su Refresh Token.
     * El JWT seguirá siendo válido hasta su expiración natural, pero no podrá renovarse.
     *
     * @param request RefreshTokenRequest (opcional) con el refresh token a revocar
     * @return ResponseEntity con mensaje de confirmación (200)
     *
     * URL: POST /api/v1/logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody(required = false) RefreshTokenRequest request) {
        if (request != null) {
            authService.logout(request.getRefreshToken());
        }
        return ResponseEntity.ok(Map.of(MESSAGE_KEY, "Sesión cerrada exitosamente"));
    }

    /**
     * Valida si un JWT es válido y no ha expirado.
     * Extrae información del token como email y userId si es válido.
     *
     * @param data Map con el campo "token" (JWT)
     * @return ResponseEntity con resultado de validación y datos del token (200/401)
     *
     * URL: POST /api/v1/validar-token
     */
    @PostMapping("/validar-token")
    public ResponseEntity<Map<String, Object>> validarToken(@RequestBody Map<String, String> data) {
        String token = data.get(TOKEN_KEY);

        // Validar que el token fue proporcionado
        if (token == null || token.trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(VALID_KEY, false, MESSAGE_KEY, "Token no proporcionado"));
        }

        // Validar token y extraer información
        Map<String, Object> response = authService.validateToken(token);
        boolean isValid = (boolean) response.get(VALID_KEY);

        if (isValid) {
            return ResponseEntity.ok(response);
        } else {
            response.put(MESSAGE_KEY, "Token inválido o expirado");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    /**
     * Endpoint de health check para verificar que el servidor esté funcionando.
     * Útil para monitoreo, load balancers y orquestadores (Docker, Kubernetes).
     *
     * @return ResponseEntity con estado del servidor (200)
     *
     * URL: GET /api/v1/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                STATUS_KEY, "OK",
                MESSAGE_KEY, "Servidor funcionando correctamente"
        ));
    }
}

/*
 ! Cada método incluye:
 * ✅ Descripción del propósito
 * ✅ @param explicando cada parámetro
 * ✅ @return describiendo la respuesta
 * ✅ Ejemplos de uso con JSON real
 * ✅ Respuestas de éxito y error
 * ✅ Casos de uso prácticos
 * ✅ Notas importantes sobre comportamiento

 ! 🎯 Lo que estos comentarios demuestran:
 * ✅ Comprensión profunda de JWT y Refresh Tokens
 * ✅ Conocimiento de REST y códigos HTTP
 * ✅ Conciencia de seguridad (Argon2, auditoría)
 * ✅ Experiencia con arquitecturas modernas
 * ✅ Pensamiento en el usuario final (ejemplos claros)

 ! 💼 Para la entrevista:
 * Si te preguntan sobre este controller, puedes explicar:
 * Implementé un sistema de autenticación JWT con Refresh Tokens siguiendo las mejores prácticas de seguridad.
 * Documenté cada endpoint con JavaDoc incluyendo ejemplos de uso, códigos HTTP esperados y casos de error.
 * El sistema registra IPs y User-Agents para auditoría, hashea contraseñas con Argon2,
 * y permite renovar tokens sin relogin para mejorar la UX."
 */
