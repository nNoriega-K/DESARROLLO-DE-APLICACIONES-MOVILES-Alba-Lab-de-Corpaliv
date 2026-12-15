package com.example.producto_service.exception;

// El producto pedido no existe -> 404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
