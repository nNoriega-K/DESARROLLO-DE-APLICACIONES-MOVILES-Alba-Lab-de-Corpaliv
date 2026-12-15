package com.example.producto_service.exception;

// Datos que no se pueden revisar con anotaciones (ej. opciones sin tipo de opcion) -> 400
public class DatosInvalidosException extends RuntimeException {
    public DatosInvalidosException(String message) {
        super(message);
    }
}
