package com.example.recuperacion_service.exception;

// auth-service no respondio (apagado o con error) -> 503
public class AuthNoDisponibleException extends RuntimeException {
    public AuthNoDisponibleException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
