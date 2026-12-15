package com.example.recuperacion_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// Paso 1: el correo de la cuenta que se quiere recuperar
public record SolicitarCodigoRequest(
    @Schema(example = "demo@correo.cl")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    String email
) {
}
