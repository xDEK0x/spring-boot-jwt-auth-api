package com.cursojava.curso.service;

import com.cursojava.curso.entity.RefreshToken;
import com.cursojava.curso.entity.Usuario;
import com.cursojava.curso.repository.RefreshTokenRepository;
import com.cursojava.curso.repository.UsuarioRepository;
import com.cursojava.curso.exception.TokenRefreshException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Servicio para la gestión de Refresh Tokens.
 * Maneja el ciclo de vida completo de los tokens de refresco:
 * creación, validación, revocación y limpieza.
 *
 * Los Refresh Tokens permiten renovar JWTs sin requerir que el usuario
 * vuelva a autenticarse, mejorando la experiencia de usuario mientras
 * se mantiene la seguridad mediante:
 * - Tokens de larga duración (7 días por defecto)
 * - Revocación individual y por usuario
 * - Auditoría por IP y User-Agent
 * - Limpieza automática de tokens expirados
 *
 * @author Rodrigo Quintana
 * @version 1.0
 * @since 2025
 */
@Service
@RequiredArgsConstructor // Lombok genera constructor con campos final
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Duración del Refresh Token en milisegundos.
     * Por defecto: 604800000 ms = 7 días
     * Se puede configurar en application.properties con 'jwt.refresh-expiration'
     *
     * Consideraciones de seguridad:
     * - Más corto = más seguro pero peor UX (usuario debe reloguearse más seguido)
     * - Más largo = mejor UX pero mayor ventana de ataque si el token es comprometido
     * - 7 días es un balance común en la industria
     */
    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshTokenDurationMs;

    /**
     * Crea un nuevo Refresh Token para un usuario.
     * Genera un UUID único y lo asocia al usuario con información de auditoría.
     *
     * @param userId ID del usuario para quien se crea el token
     * @param ipAddress IP del cliente (para auditoría y detección de fraudes)
     * @param userAgent Información del navegador/dispositivo (para auditoría)
     * @return RefreshToken creado y persistido en la base de datos
     * @throws RuntimeException si el usuario no existe
     *
     * Proceso:
     * 1. Verifica que el usuario exista
     * 2. Genera un UUID aleatorio (estadísticamente único)
     * 3. Calcula fecha de expiración (ahora + 7 días)
     * 4. Registra IP y User-Agent para auditoría
     * 5. Persiste en base de datos
     *
     * Caso de uso:
     * - Se llama automáticamente al hacer login o registro
     * - Permite renovar JWT durante 7 días sin reautenticación
     *
     * Nota de seguridad:
     * - UUID v4 tiene 2^122 combinaciones posibles (colisiones prácticamente imposibles)
     * - Se almacena en texto plano ya que no es sensible como una contraseña
     */
    public RefreshToken createRefreshToken(Long userId, String ipAddress, String userAgent) {
        // Verificar existencia del usuario
        Usuario usuario = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + userId));

        // Construir y persistir Refresh Token
        RefreshToken refreshToken = RefreshToken.builder()
                .usuario(usuario)
                .token(UUID.randomUUID().toString()) // Genera UUID único
                .expiryDate(Instant.now().plusMillis(refreshTokenDurationMs)) // Ahora + 7 días
                .createdAt(Instant.now())
                .ipAddress(ipAddress) // Para auditoría
                .userAgent(userAgent) // Para auditoría
                .revoked(false) // Activo por defecto
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Busca un Refresh Token por su valor UUID.
     * Utilizado cuando el cliente solicita renovar su JWT.
     *
     * @param token String UUID del refresh token
     * @return Optional con el RefreshToken si existe, vacío si no
     *
     * Nota:
     * - Retorna Optional para manejar casos donde el token no existe
     * - No verifica expiración ni revocación (usar verifyExpiration para eso)
     */
    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    /**
     * Verifica que un Refresh Token sea válido y no haya expirado o sido revocado.
     * Si el token es inválido, lo elimina de la base de datos automáticamente.
     *
     * @param token RefreshToken a verificar
     * @return El mismo token si es válido
     * @throws TokenRefreshException si el token expiró o fue revocado
     *
     * Validaciones realizadas:
     * 1. Verifica que no esté expirado (comparando con Instant.now())
     * 2. Verifica que no esté revocado (campo revoked = false)
     *
     * Comportamiento ante token inválido:
     * - Elimina el token de la BD (limpieza automática)
     * - Lanza excepción con mensaje descriptivo
     * - El cliente debe solicitar nuevo login
     *
     * Casos de uso:
     * - Usuario intenta renovar JWT después de hacer logout (token revocado)
     * - Usuario intenta renovar JWT después de 7 días (token expirado)
     * - Admin revocó manualmente el token por seguridad
     */
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.isExpired() || token.isRevoked()) {
            // Limpiar token inválido de la BD
            refreshTokenRepository.delete(token);

            throw new TokenRefreshException(
                    token.getToken(),
                    "Token expirado o revocado"
            );
        }
        return token;
    }

    /**
     * Revoca todos los Refresh Tokens de un usuario específico.
     * Útil para cerrar todas las sesiones de un usuario simultáneamente.
     *
     * @param userId ID del usuario cuyas sesiones se revocarán
     *
     * @Transactional asegura que todos los tokens se revoquen atómicamente
     * o ninguno si hay un error.
     *
     * Casos de uso:
     * - Usuario cambia su contraseña → cerrar todas las sesiones
     * - Sospecha de cuenta comprometida → invalidar todos los accesos
     * - Admin bloquea cuenta → cerrar sesiones activas
     * - Usuario solicita "cerrar sesión en todos los dispositivos"
     *
     * Nota:
     * - No elimina los tokens, solo los marca como revoked = true
     * - Permite mantener historial de auditoría
     * - Los JWTs activos seguirán válidos hasta su expiración (1 hora)
     */
    @Transactional
    public void revokeByUserId(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    /**
     * Revoca un Refresh Token específico.
     * Utilizado en el logout normal (cerrar sesión en un dispositivo).
     *
     * @param token String UUID del refresh token a revocar
     *
     * @Transactional asegura consistencia de datos.
     *
     * Proceso:
     * 1. Busca el token en la BD
     * 2. Si existe, marca revoked = true
     * 3. Persiste el cambio
     * 4. Si no existe, no hace nada (idempotente)
     *
     * Comportamiento:
     * - Es seguro llamar múltiples veces (idempotente)
     * - Si el token no existe, no lanza error
     * - El token revocado no se puede usar para renovar JWT
     *
     * Caso de uso típico:
     * - Usuario hace click en "Cerrar sesión"
     * - Frontend envía refresh token al endpoint /logout
     * - Este método revoca el token
     * - Frontend elimina JWT y refresh token del almacenamiento
     */
    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.findByToken(token)
                .ifPresent(rt -> {
                    rt.setRevoked(true);
                    refreshTokenRepository.save(rt);
                });
    }

    /**
     * Elimina físicamente tokens expirados de la base de datos.
     * Debe ejecutarse periódicamente para mantener la BD limpia.
     *
     * @return Número de tokens eliminados (siempre 0 en esta implementación)
     *
     * @Transactional asegura que la eliminación sea atómica.
     *
     * Recomendaciones de uso:
     * - Ejecutar con @Scheduled diariamente (e.g., 3 AM)
     * - Ejecutar después de períodos de alta actividad
     * - Monitorear la cantidad de registros eliminados
     *
     * Ejemplo de configuración con Spring Scheduler:
     * <pre>
     * @Scheduled(cron = "0 0 3 * * ?") // Todos los días a las 3 AM
     * public void cleanupExpiredTokens() {
     *     int deleted = refreshTokenService.deleteExpiredTokens();
     *     log.info("Limpiados {} tokens expirados", deleted);
     * }
     * </pre>
     *
     * Nota:
     * - Actualmente retorna 0 (podrías mejorar para retornar COUNT real)
     * - Solo elimina tokens expirados, no revocados (para mantener auditoría)
     * - Considera hacer backup antes de eliminar si necesitas auditoría histórica
     */
    @Transactional
    public int deleteExpiredTokens() {
        refreshTokenRepository.deleteExpiredTokens(Instant.now());
        return 0; // TODO: Retornar cantidad real de registros eliminados
    }

    /**
     * Cuenta las sesiones activas de un usuario.
     * Útil para mostrar en dashboard o limitar sesiones concurrentes.
     *
     * @param userId ID del usuario
     * @return Número de Refresh Tokens activos (no expirados ni revocados)
     *
     * Sesión activa significa:
     * - Refresh Token no revocado (revoked = false)
     * - Refresh Token no expirado (expiryDate > now)
     *
     * Casos de uso:
     * - Mostrar "Dispositivos activos" en panel de usuario
     * - Limitar número de sesiones simultáneas (e.g., máximo 5 dispositivos)
     * - Dashboard de admin: usuarios con más sesiones
     * - Detección de anomalías (usuario con 20 sesiones activas → sospechoso)
     *
     * Ejemplo de uso:
     * <pre>
     * long sessions = refreshTokenService.countActiveSessions(userId);
     * if (sessions > 5) {
     *     // Revocar sesiones más antiguas
     *     // O mostrar advertencia al usuario
     * }
     * </pre>
     */
    public long countActiveSessions(Long userId) {
        return refreshTokenRepository.countActiveByUserId(userId, Instant.now());
    }
}

/*
! 🎯 Lo que esta documentación demuestra:
* ✅ Comprensión profunda de Refresh Tokens y su propósito
* ✅ Conocimiento de seguridad (UUIDs, trade-offs, auditoría)
* ✅ Experiencia con transacciones (@Transactional)
* ✅ Pensamiento en operaciones (limpieza periódica, monitoreo)
* ✅ Conciencia de casos de uso reales (cambio de contraseña, cuentas comprometidas)
* ✅ Habilidad para documentar conceptos complejos claramente

! 💼 Para la entrevista sobre este Service:
* RefreshTokenService maneja todo el ciclo de vida de los tokens de refresco.
* Implementé revocación a nivel individual y por usuario, lo cual es crítico
* cuando alguien cambia su contraseña o detectamos actividad sospechosa.
* También incluí auditoría con IP y User-Agent para rastrear sesiones.
* Agregué un método para contar sesiones activas que permite implementar límites de dispositivos concurrentes.
* Y documenté un patrón con @Scheduled para limpieza periódica de tokens expirados, manteniendo la base de datos optimizada."
*/
