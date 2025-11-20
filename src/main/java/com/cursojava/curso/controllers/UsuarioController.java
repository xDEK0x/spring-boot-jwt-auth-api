package com.cursojava.curso.controllers;

import com.cursojava.curso.dto.UsuarioSearchRequest;
import com.cursojava.curso.entity.Usuario;
import com.cursojava.curso.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para gestión de usuarios (CRUD).
 * Expone endpoints para leer, actualizar y eliminar usuarios.
 * La creación de usuarios se maneja en AuthController para asegurar el flujo de autenticación.
 *
 * @author Rodrigo Quintana
 * @version 2.0
 * @since 2025
 */
@RestController
@RequestMapping("/api/v1") // Prefijo base para todos los endpoints de este controlador
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    /**
     * Obtiene un usuario específico por su ID.
     * Útil para consultar detalles de perfil o información de un usuario en particular.
     *
     * @param id El ID único del usuario a buscar
     * @return ResponseEntity con el Usuario encontrado (200) o 404 si no existe
     *
     * URL: GET /api/v1/usuario/{id}
     */
    @GetMapping("/usuario/{id}")
    public ResponseEntity<Usuario> getUser(@PathVariable Long id) {
        Usuario usuario = usuarioService.getUserById(id);
        if (usuario != null) {
            return ResponseEntity.ok(usuario);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtiene la lista completa de todos los usuarios registrados.
     * Útil para paneles administrativos, listas de usuarios o reportes.
     *
     * @return ResponseEntity con lista de todos los usuarios (200)
     *
     * URL: GET /api/v1/usuarios
     */
    @GetMapping("/usuarios")
    public ResponseEntity<List<Usuario>> getUsers() {
        List<Usuario> usuarios = usuarioService.getUsers();
        return ResponseEntity.ok(usuarios);
    }

    /**
     * Actualiza los datos de un usuario existente.
     * Permite modificar información como nombre, apellido, email, etc.
     * La contraseña debe actualizarse mediante endpoints específicos de seguridad.
     *
     * @param id El ID del usuario a actualizar
     * @param usuario Objeto Usuario con los nuevos datos
     * @return ResponseEntity con mensaje de éxito (200) o 404 si el usuario no existe
     *
     * URL: PUT /api/v1/usuarios/{id}
     */
    @PutMapping("/usuarios/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody Usuario usuario) {
        Usuario updatedUser = usuarioService.updateUser(id, usuario);
        if (updatedUser != null) {
            return ResponseEntity.ok("Usuario actualizado exitosamente");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Elimina un usuario por su ID.
     * Realiza un borrado lógico o físico según la configuración del servicio.
     * Se recomienda implementar confirmación en el frontend antes de ejecutar.
     *
     * @param id El ID del usuario a eliminar
     * @return ResponseEntity con mensaje de éxito (200) o 404 si el usuario no existe
     *
     * URL: DELETE /api/v1/usuarios/{id}
     */
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        boolean deleted = usuarioService.deleteUser(id);
        if (deleted) {
            return ResponseEntity.ok("Usuario eliminado exitosamente");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca usuarios por su nombre.
     * Realiza una búsqueda parcial (LIKE) e insensible a mayúsculas/minúsculas.
     * Ideal para funcionalidades de autocompletado o búsqueda rápida.
     *
     * @param name El término de búsqueda para el nombre
     * @return ResponseEntity con lista de usuarios que coinciden con la búsqueda (200)
     *
     * URL: GET /api/v1/usuarios/search?name=juan
     */
    @GetMapping("/usuarios/search")
    public ResponseEntity<List<Usuario>> searchUsersByName(@RequestParam String name) {
        List<Usuario> usuarios = usuarioService.searchByName(name);
        return ResponseEntity.ok(usuarios);
    }

    /**
     * Búsqueda avanzada y dinámica de usuarios.
     * Acepta criterios opcionales (nombre, apellido, email) en el cuerpo de la petición.
     * Permite filtros combinados para búsquedas más específicas en paneles administrativos.
     *
     * @param searchRequest DTO con los parámetros de búsqueda
     * @return ResponseEntity con lista de usuarios que cumplen los criterios (200)
     *
     * URL: POST /api/v1/usuarios/search-advanced
     * Body: { "nombre": "juan", "email": "example.com" }
     */
    @PostMapping("/usuarios/search-advanced")
    public ResponseEntity<List<Usuario>> advancedUserSearch(@RequestBody UsuarioSearchRequest searchRequest) {
        List<Usuario> usuarios = usuarioService.searchByCriteria(searchRequest);
        return ResponseEntity.ok(usuarios);
    }
}

/*
 ! Cada método incluye:
 * ✅ Descripción clara del propósito y caso de uso
 * ✅ @param explicando cada parámetro de entrada
 * ✅ @return describiendo la respuesta esperada
 * ✅ URLs de ejemplo para testing
 * ✅ Códigos HTTP apropiados (200, 404)
 * ✅ Contexto de uso práctico

 ! 🎯 Arquitectura implementada:
 * ✅ Separación de responsabilidades (Controller → Service → Repository)
 * ✅ RESTful API siguiendo convenciones estándar
 * ✅ Endpoints descriptivos y semánticos
 * ✅ Búsqueda simple y avanzada para diferentes necesidades
 * ✅ Operaciones CRUD completas excepto creación (manejada por AuthController)

 ! 💼 Para la entrevista:
 * Si te preguntan sobre este controller, puedes explicar:
 * "Implementé un controlador REST para la gestión completa de usuarios con operaciones CRUD.
 * La creación está delegada a AuthController para mantener el flujo de registro y autenticación unificado.
 * Incluí dos tipos de búsqueda: una simple por query params para casos básicos,
 * y otra avanzada con POST para filtros combinados más complejos.
 * Cada endpoint retorna códigos HTTP apropiados y está documentado con JavaDoc completo."
 */