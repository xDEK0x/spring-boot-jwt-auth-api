package com.cursojava.curso.dto;

import lombok.Data;

/**
 * DTO para encapsular los parámetros de búsqueda dinámica de usuarios.
 * Todos los campos son opcionales.
 */
@Data
public class UsuarioSearchRequest {
    private String nombre;
    private String apellido;
    private String email;
}
