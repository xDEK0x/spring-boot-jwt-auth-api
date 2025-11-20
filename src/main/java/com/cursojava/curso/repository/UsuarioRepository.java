package com.cursojava.curso.repository;

import com.cursojava.curso.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Spring Data JPA para la entidad Usuario.
 * Proporciona todas las operaciones CRUD básicas (save, findById, findAll, delete)
 * y permite definir consultas personalizadas a través de nombres de métodos.
 * También incluye la funcionalidad del repositorio personalizado UsuarioRepositoryCustom.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long>, UsuarioRepositoryCustom {

    /**
     * Busca un usuario por su dirección de email.
     * Spring Data JPA genera automáticamente la consulta a partir del nombre del método.
     * @param email El email a buscar.
     * @return Un Optional que contiene el Usuario si se encuentra, o un Optional vacío si no.
     */
    Optional<Usuario> findByEmail(String email);

    /**
     * Busca usuarios cuyo nombre contenga el término de búsqueda, ignorando mayúsculas y minúsculas.
     * Spring Data JPA genera automáticamente la consulta LIKE a partir del nombre del método.
     * @param nombre El término de búsqueda para el nombre.
     * @return Una lista de usuarios que coinciden con el criterio.
     */
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);
}
