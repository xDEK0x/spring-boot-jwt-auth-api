package com.cursojava.curso.service;

import com.cursojava.curso.dto.AuthenticationResponse;
import com.cursojava.curso.dto.RegistroRequest;
import com.cursojava.curso.entity.RefreshToken;
import com.cursojava.curso.entity.Usuario;
import com.cursojava.curso.exception.TokenRefreshException;
import com.cursojava.curso.repository.UsuarioRepository;
import com.cursojava.curso.utils.JWTUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Service that orchestrates the business logic for authentication and authorization.
 * Responsible for processes like login, registration, token refresh, and logout.
 */
@Service
public class AuthService {

    @Autowired
    private UsuarioRepository usuarioRepository; // Spring Data JPA repository

    @Autowired
    private UsuarioService usuarioService; // Service for user management (e.g., registration)

    @Autowired
    private JWTUtil jwtUtil; // Utility for creating and validating JSON Web Tokens

    @Autowired
    private RefreshTokenService refreshTokenService; // Service for refresh token management

    @Autowired
    private PasswordEncoder passwordEncoder; // Password encoder for hashing

    @Value("${security.jwt.ttlMillis:3600000}")
    private Long jwtExpiration; // JWT token lifetime in milliseconds

    /**
     * Processes a user's login request.
     * @param email The user's email.
     * @param password The user's plain text password.
     * @param ipAddress The IP address from which the request is made.
     * @param userAgent The client's user agent.
     * @return An AuthenticationResponse object with tokens if credentials are valid, or null otherwise.
     */
    public AuthenticationResponse login(String email, String password, String ipAddress, String userAgent) {
        Optional<Usuario> userOptional = usuarioRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return null; // User not found
        }

        Usuario verifiedUser = userOptional.get();

        if (!passwordEncoder.matches(password, verifiedUser.getPassword())) {
            return null; // Incorrect password
        }

        return createAuthenticationResponse(verifiedUser, ipAddress, userAgent, "Login successful");
    }

    /**
     * Registers a new user in the system.
     * @param registerRequest DTO with the user's registration information.
     * @param ipAddress The IP address from which the request is made.
     * @param userAgent The client's user agent.
     * @return An AuthenticationResponse object with tokens for the new user.
     */
    public AuthenticationResponse register(RegistroRequest registerRequest, String ipAddress, String userAgent) {
        if (usuarioRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new RuntimeException("Email is already registered."); // Or a more specific exception
        }

        Usuario newUser = new Usuario();
        newUser.setNombre(registerRequest.getNombre());
        newUser.setApellido(registerRequest.getApellido());
        newUser.setEmail(registerRequest.getEmail());
        newUser.setPassword(registerRequest.getPassword()); // Password will be hashed in UsuarioService
        newUser.setTelefono(registerRequest.getTelefono());

        Usuario registeredUser = usuarioService.registerUser(newUser);
        return createAuthenticationResponse(registeredUser, ipAddress, userAgent, "User registered successfully");
    }

    /**
     * Refreshes a JWT using a refresh token.
     * @param refreshTokenStr The refresh token as a string.
     * @return An AuthenticationResponse object with a new JWT.
     * @throws TokenRefreshException if the refresh token is invalid or expired.
     */
    public AuthenticationResponse refreshToken(String refreshTokenStr) {
        RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenStr)
                .orElseThrow(() -> new TokenRefreshException(refreshTokenStr, "Refresh token not found"));

        refreshToken = refreshTokenService.verifyExpiration(refreshToken);
        Usuario user = refreshToken.getUsuario();

        String newJwtToken = jwtUtil.create(String.valueOf(user.getId()), user.getEmail());

        return AuthenticationResponse.builder()
                .token(newJwtToken)
                .refreshToken(refreshTokenStr)
                .type("Bearer")
                .expiresIn(jwtExpiration)
                .username(user.getEmail())
                .message("Token refreshed successfully")
                .build();
    }

    /**
     * Logs out a user by revoking their refresh token.
     * @param refreshToken The refresh token to revoke.
     */
    public void logout(String refreshToken) {
        if (refreshToken != null) {
            refreshTokenService.revokeToken(refreshToken);
        }
    }

    /**
     * Validates a JWT.
     * @param token The JWT to validate.
     * @return A map with the validation status and token information if valid.
     */
    public Map<String, Object> validateToken(String token) {
        Map<String, Object> response = new HashMap<>();
        boolean isValid = jwtUtil.isValid(token);
        response.put("valid", isValid);

        if (isValid) {
            response.put("email", jwtUtil.getValue(token));
            response.put("userId", jwtUtil.getKey(token));
            response.put("message", "Token is valid");
        }
        return response;
    }

    /**
     * Helper method to create the authentication response.
     * @param user The user for whom the response is created.
     * @param ipAddress The client's IP address.
     * @param userAgent The client's user agent.
     * @param message A message to include in the response.
     * @return An AuthenticationResponse object.
     */
    private AuthenticationResponse createAuthenticationResponse(Usuario user, String ipAddress, String userAgent, String message) {
        String jwtToken = jwtUtil.create(String.valueOf(user.getId()), user.getEmail());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId(), ipAddress, userAgent);

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken.getToken())
                .type("Bearer")
                .expiresIn(jwtExpiration)
                .username(user.getEmail())
                .message(message)
                .build();
    }

    /**
     * Gets the client's IP address from the HTTP request.
     * @param request The HTTP request.
     * @return The client's IP address.
     */
    public String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
