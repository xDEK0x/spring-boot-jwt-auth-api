package com.cursojava.curso.filters;

import com.cursojava.curso.utils.JWTUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Filtro de seguridad JWT.
 * Intercepta todas las peticiones HTTP y valida el token JWT,
 * Estableciendo la autenticación en el contexto de Spring Security.
 */
@Component
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    @Autowired
    private JWTUtil jwtUtil;

    private final Logger log = LoggerFactory.getLogger(JWTAuthorizationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // Spring Security ya controla qué rutas requieren token.
        // Este filtro solo debe intentar autenticar si el token existe.
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            try {
                String token = authHeader.substring(7); // Quitar "Bearer "

                if (jwtUtil.isValid(token)) {
                    // Token válido, creamos un objeto de autenticación para Spring
                    String email = jwtUtil.getValue(token);
                    String userId = jwtUtil.getKey(token);

                    // Creamos el objeto de autenticación de Spring Security.
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            Collections.emptyList()
                    );

                    // Establecemos el usuario autenticado en el contexto de seguridad.
                    SecurityContextHolder.getContext().setAuthentication(authentication);

                    log.debug("Token válido. Usuario autenticado: {} (ID: {})", email, userId);

                    // Opcional: Agregar información del usuario al request (para usar en Controllers)
                    request.setAttribute("userId", userId);
                    request.setAttribute("userEmail", email);

                } else {
                    log.warn("Token inválido o expirado. No se establecerá la autenticación.");
                    // No hacemos nada, permitiendo que SecurityChain decida si es necesario un 401.
                }

            } catch (Exception e) {
                log.error("Error al procesar el token JWT: {}", e.getMessage());
                // No autenticar, el SecurityConfig manejará el acceso a la ruta.
            }
        }

        // Continuamos la cadena de filtros. Si la ruta es protegida y no se autenticó,
        // Spring Security la rechazará al finalizar los filtros.
        filterChain.doFilter(request, response);
    }

}
