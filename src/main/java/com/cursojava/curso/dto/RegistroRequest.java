package com.cursojava.curso.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data Transfer Object (DTO) para la solicitud de registro de un nuevo usuario.
 * Define la estructura y las reglas de validación para los datos de entrada del endpoint de registro.
 */
@Data
public class RegistroRequest {

    /**
     * El nombre del usuario. No puede estar en blanco.
     */
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    /**
     * El apellido del usuario. No puede estar en blanco.
     */
    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

    /**
     * El número de teléfono del usuario. Es opcional.
     */
    private String telefono;

    /**
     * La dirección de email del usuario. Debe ser un formato de email válido y no puede estar en blanco.
     */
    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    private String email;

    /**
     * La contraseña del usuario. Debe tener al menos 8 caracteres y no puede estar en blanco.
     */
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;
}
