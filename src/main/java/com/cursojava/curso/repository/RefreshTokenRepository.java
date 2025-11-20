package com.cursojava.curso.repository;

import com.cursojava.curso.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Busca un refresh token por su valor
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Revoca todos los refresh tokens de un usuario (marca como revoked)
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revoked = true WHERE rt.usuario.id = :userId")
    void revokeAllByUserId(@Param("userId") Long userId);

    /**
     * Elimina tokens expirados (limpieza periódica)
     */
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiryDate < :now")
    void deleteExpiredTokens(@Param("now") Instant now);

    /**
     * Elimina todos los tokens de un usuario
     */
    void deleteByUsuarioId(Long userId);

    /**
     * Cuenta tokens activos de un usuario
     */
    @Query("SELECT COUNT(rt) FROM RefreshToken rt " +
            "WHERE rt.usuario.id = :userId " +
            "AND rt.revoked = false " +
            "AND rt.expiryDate > :now")
    long countActiveByUserId(@Param("userId") Long userId, @Param("now") Instant now);
}