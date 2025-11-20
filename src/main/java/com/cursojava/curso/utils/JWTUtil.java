package com.cursojava.curso.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

/**
 * Utilidad para generar y validar tokens JWT
 * Compatible con JJWT 0.12+ (versión moderna)
 * Adaptado para el proyecto de Curso Java Fullstack
 */
@Component
public class JWTUtil {

    private final String key;
    private final String issuer;
    private final long ttlMillis;
    private final Logger log = LoggerFactory.getLogger(JWTUtil.class);

    /**
     * Constructor utilizado por Spring para inyectar los valores
     * de las propiedades al inicializar el bean.
     */
    @Autowired
    public JWTUtil(@Value("${security.jwt.secret}") String key,
                   @Value("${security.jwt.issuer}") String issuer,
                   @Value("${security.jwt.ttlMillis}") long ttlMillis) {
        this.key = key;
        this.issuer = issuer;
        this.ttlMillis = ttlMillis;
    }

    /**
     * Obtiene la clave secreta para firmar los tokens
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(key);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Crea un nuevo token JWT
     *
     * @param id      ID único del token (ID del usuario)
     * @param subject Email del usuario
     * @return Token JWT firmado
     */
    public String create(String id, String subject) {
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);

        log.info("Creando token JWT para usuario: {}", subject);

        // Construir el token JWT
        var builder = Jwts.builder()
                .id(id)
                .subject(subject)
                .issuer(issuer)
                .issuedAt(now)
                .signWith(getSigningKey());

        // Agregar fecha de expiración si está configurada
        if (ttlMillis > 0) {
            long expMillis = nowMillis + ttlMillis;
            Date exp = new Date(expMillis);
            builder.expiration(exp);
            log.debug("Token expirará en: {}", exp);
        }

        return builder.compact();
    }

    /**
     * Obtiene el subject del token (email del usuario)
     *
     * @param jwt Token JWT
     * @return Email del usuario
     */
    public String getValue(String jwt) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(jwt)
                    .getPayload();

            return claims.getSubject();
        } catch (Exception e) {
            log.error("Error al obtener valor del token: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Obtiene el ID del token (ID del usuario)
     *
     * @param jwt Token JWT
     * @return ID del usuario
     */
    public String getKey(String jwt) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(jwt)
                    .getPayload();

            return claims.getId();
        } catch (Exception e) {
            log.error("Error al obtener ID del token: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Valida si el token es válido y no ha expirado
     *
     * @param jwt Token JWT
     * @return true si es válido, false si no
     */
    public boolean isValid(String jwt) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(jwt);
            log.debug("Token válido");
            return true;
        } catch (Exception e) {
            log.error("Token inválido: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene la fecha de expiración del token
     *
     * @param jwt Token JWT
     * @return Fecha de expiración
     */
    public Date getExpiration(String jwt) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(jwt)
                    .getPayload();  

            return claims.getExpiration();
        } catch (Exception e) {
            log.error("Error al obtener expiración del token: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Verifica si el token ha expirado
     *
     * @param jwt Token JWT
     * @return true si ha expirado, false si no
     */
    public boolean isExpired(String jwt) {
        try {
            Date expiration = getExpiration(jwt);
            return expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
}