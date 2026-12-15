package com.example.recuperacion_service.exception;

// El codigo no existe, ya vencio, ya se uso, esta bloqueado o se escribio mal -> 400
public class CodigoInvalidoException extends RuntimeException {
    public CodigoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
