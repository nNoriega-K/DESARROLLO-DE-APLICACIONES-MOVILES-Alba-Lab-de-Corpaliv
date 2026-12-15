package com.example.recuperacion_service.exception;

import java.time.OffsetDateTime;

// Mismo formato de error que producto-service y donacion-service: la app lee "message"
public record ApiErrorResponse(
    OffsetDateTime timestamp,
    int status,
    String error,
    String message,
    String path
) {
}
