package com.cursojava.curso.repository;

import com.cursojava.curso.dto.UsuarioSearchRequest;
import com.cursojava.curso.entity.Usuario;

import java.util.List;

/**
 * Interfaz para métodos de repositorio personalizados que requieren una implementación manual,
 * como consultas dinámicas con EntityManager.
 */
public interface UsuarioRepositoryCustom {

    /**
     * Realiza una búsqueda dinámica de usuarios basada en criterios opcionales.
     * @param searchRequest DTO que contiene los parámetros de búsqueda (nombre, apellido, email).
     * @return Una lista de usuarios que coinciden con los criterios proporcionados.
     */
    List<Usuario> findByCriteria(UsuarioSearchRequest searchRequest);
}
