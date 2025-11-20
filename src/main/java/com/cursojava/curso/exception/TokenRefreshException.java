package com.cursojava.curso.exception;

public class TokenRefreshException extends RuntimeException {

    public TokenRefreshException(String token, String message) {
        super(String.format("Error al procesar refresh token [%s]: %s", token, message));
    }
}