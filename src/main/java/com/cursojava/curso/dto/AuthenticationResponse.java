package com.cursojava.curso.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationResponse {

    private String token;           // JWT token
    private String refreshToken;    // Refresh token
    private String type;            // "Bearer"
    private Long expiresIn;         // Tiempo de expiración en ms
    private String username;        // Nombre de usuario
    private List<String> roles;     // Roles del usuario (opcional)
    private String message;         // Mensaje de respuesta (opcional)
}