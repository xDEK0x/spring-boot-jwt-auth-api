package com.cursojava.curso.service;

import com.cursojava.curso.dto.UsuarioSearchRequest;
import com.cursojava.curso.entity.Usuario;
import com.cursojava.curso.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for handling business logic related to users.
 * Centralizes CRUD operations and other user-related logic.
 */
@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository; // Spring Data JPA repository

    @Autowired
    private PasswordEncoder passwordEncoder; // Password encoder for hashing

    /**
     * Retrieves a user by their ID.
     * @param id The ID of the user.
     * @return The found user or null if not found.
     */
    @Transactional(readOnly = true)
    public Usuario getUserById(Long id) {
        return usuarioRepository.findById(id).orElse(null);
    }

    /**
     * Retrieves a list of all users.
     * @return A list of all users.
     */
    @Transactional(readOnly = true)
    public List<Usuario> getUsers() {
        return usuarioRepository.findAll();
    }

    /**
     * Registers a new user and hashes their password.
     * @param usuario The user to register with a plain text password.
     * @return The saved user with their assigned ID.
     */
    @Transactional
    public Usuario registerUser(Usuario usuario) {
        String hashedPassword = passwordEncoder.encode(usuario.getPassword());
        usuario.setPassword(hashedPassword);
        return usuarioRepository.save(usuario);
    }

    /**
     * Updates an existing user using JPA's "Dirty Checking" mechanism.
     * @param id The ID of the user to update.
     * @param userWithNewData The Usuario object with the new data.
     * @return The updated user or null if the original user was not found.
     */
    @Transactional
    public Usuario updateUser(Long id, Usuario userWithNewData) {
        return usuarioRepository.findById(id).map(existingUser -> {
            existingUser.setNombre(userWithNewData.getNombre());
            existingUser.setApellido(userWithNewData.getApellido());
            existingUser.setEmail(userWithNewData.getEmail());
            existingUser.setTelefono(userWithNewData.getTelefono());

            if (userWithNewData.getPassword() != null && !userWithNewData.getPassword().isEmpty()) {
                String hashedPassword = passwordEncoder.encode(userWithNewData.getPassword());
                existingUser.setPassword(hashedPassword);
            }
            return existingUser;
        }).orElse(null);
    }

    /**
     * Deletes a user by their ID.
     * @param id The ID of the user to delete.
     * @return true if the user was deleted, false if not found.
     */
    @Transactional
    public boolean deleteUser(Long id) {
        if (usuarioRepository.existsById(id)) {
            usuarioRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Searches for users by name.
     * @param name The name to search for.
     * @return A list of users matching the name.
     */
    @Transactional(readOnly = true)
    public List<Usuario> searchByName(String name) {
        return usuarioRepository.findByNombreContainingIgnoreCase(name);
    }

    /**
     * Performs a dynamic search for users using optional criteria.
     * This method delegates to the custom repository implementation that uses EntityManager.
     * @param searchRequest DTO with the search parameters.
     * @return A list of users matching the criteria.
     */
    @Transactional(readOnly = true)
    public List<Usuario> searchByCriteria(UsuarioSearchRequest searchRequest) {
        return usuarioRepository.findByCriteria(searchRequest);
    }
}
