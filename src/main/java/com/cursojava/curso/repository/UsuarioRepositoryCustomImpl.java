package com.cursojava.curso.repository;

import com.cursojava.curso.dto.UsuarioSearchRequest;
import com.cursojava.curso.entity.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del repositorio personalizado para búsquedas dinámicas de usuarios.
 * Utiliza EntityManager y la Criteria API de JPA para construir la consulta.
 */
@Repository
public class UsuarioRepositoryCustomImpl implements UsuarioRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Usuario> findByCriteria(UsuarioSearchRequest searchRequest) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Usuario> query = cb.createQuery(Usuario.class);
        Root<Usuario> usuarioRoot = query.from(Usuario.class);

        List<Predicate> predicates = new ArrayList<>();

        // Añadir predicado para 'nombre' si se proporciona
        if (searchRequest.getNombre() != null && !searchRequest.getNombre().isEmpty()) {
            predicates.add(cb.like(cb.lower(usuarioRoot.get("nombre")), "%" + searchRequest.getNombre().toLowerCase() + "%"));
        }

        // Añadir predicado para 'apellido' si se proporciona
        if (searchRequest.getApellido() != null && !searchRequest.getApellido().isEmpty()) {
            predicates.add(cb.like(cb.lower(usuarioRoot.get("apellido")), "%" + searchRequest.getApellido().toLowerCase() + "%"));
        }

        // Añadir predicado para 'email' si se proporciona
        if (searchRequest.getEmail() != null && !searchRequest.getEmail().isEmpty()) {
            predicates.add(cb.like(cb.lower(usuarioRoot.get("email")), "%" + searchRequest.getEmail().toLowerCase() + "%"));
        }

        // Construir la cláusula WHERE con los predicados
        query.where(cb.and(predicates.toArray(new Predicate[0])));

        return entityManager.createQuery(query).getResultList();
    }
}
