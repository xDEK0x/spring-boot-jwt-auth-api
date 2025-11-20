package com.cursojava.curso.security;

import com.cursojava.curso.filters.JWTAuthorizationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

/**
 * Configuración principal de Spring Security para la API REST.
 * Esta clase centraliza todas las reglas de seguridad, la política de sesiones,
 * la configuración de CORS y la definición de beans de seguridad como el PasswordEncoder.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JWTAuthorizationFilter jwtAuthorizationFilter;

    @Value("${cors.allowed-origins:*}")
    private String[] allowedOrigins;

    /**
     * Define la cadena de filtros de seguridad principal de la aplicación.
     * Aquí se configuran las reglas de autorización, la gestión de sesiones y los filtros personalizados.
     * @param http Objeto HttpSecurity para construir la configuración de seguridad.
     * @return La SecurityFilterChain configurada.
     * @throws Exception si ocurre un error durante la configuración.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. Deshabilitar CSRF (Cross-Site Request Forgery), ya que no se usan cookies de sesión.
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Configurar la gestión de sesiones como STATELESS.
                // Esto le indica a Spring Security que no cree ni utilice sesiones HTTP.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                // 3. Definir las reglas de autorización para las peticiones HTTP.
                .authorizeHttpRequests(authorize -> authorize
                        // === RUTAS PÚBLICAS (no requieren autenticación) ===
                        .requestMatchers(
                                "/api/v1/login",
                                "/api/v1/registro",
                                "/api/v1/health",
                                "/api/v1/validar-token",
                                "/api/v1/refresh-token",
                                // Recursos estáticos para frontend
                                "/login.html",
                                "/registrar.html",
                                "/api-tester.html",
                                "/css/**",
                                "/js/**",
                                "/img/**",
                                "/vendor/**",
                                "/*.html",
                                "/*.css",
                                "/*.js",
                                "/favicon.ico"
                        ).permitAll()

                        // Permitir peticiones OPTIONS para el pre-flight de CORS.
                        .requestMatchers("OPTIONS", "/**").permitAll()

                        // === RUTAS PROTEGIDAS (requieren un JWT válido) ===
                        .anyRequest().authenticated()
                )

                // 4. Añadir nuestro filtro personalizado de JWT antes del filtro estándar de Spring.
                .addFilterBefore(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * Configura el filtro global de CORS (Cross-Origin Resource Sharing).
     * Permite que el frontend (u otros clientes) que se ejecutan en un origen diferente
     * puedan realizar peticiones a esta API.
     * @return El CorsFilter configurado.
     */
    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();

        // Permitir que el navegador envíe credenciales (como cookies o headers de autorización).
        config.setAllowCredentials(true);

        // Orígenes permitidos (leídos desde application.properties)
        config.setAllowedOriginPatterns(List.of(allowedOrigins));

        // Métodos HTTP permitidos (GET, POST, etc.).
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Headers HTTP permitidos en las peticiones.
        config.setAllowedHeaders(Arrays.asList("*"));

        // Headers que el cliente podrá leer en la respuesta (ej. para exponer el header 'Authorization').
        config.setExposedHeaders(Arrays.asList("Authorization"));

        // Aplicar esta configuración a todas las rutas de la API.
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }

    /**
     * Define el bean para el codificador de contraseñas que se usará en toda la aplicación.
     * Se utiliza Argon2, un algoritmo de hasheo moderno y resistente a ataques de fuerza bruta.
     * @return Una instancia de PasswordEncoder configurada con Argon2.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // Utiliza la implementación de Argon2 con los parámetros por defecto recomendados por Spring Security.
        return Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    }
}
