package com.cursojava.curso.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity // Anotación para indicar que esta clase es una entidad JPA
@Table(name = "usuarios") // Anotación para mapear la clase a una tabla de base de datos
@Data // Anotación de Lombok para generar automáticamente los métodos getter, setter, toString, equals y hashCode
public class Usuario {

    // Clase modelo para representar un usuario
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 40)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 40)
    private String apellido;

    @Column(name = "telefono", length = 40)
    private String telefono;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    // ¡Eso es todo! Lombok genera automáticamente:
    // - Todos los getters y setters
    // - toString()
    // - equals() y hashCode()
    // - Constructor vacío (por defecto)
}