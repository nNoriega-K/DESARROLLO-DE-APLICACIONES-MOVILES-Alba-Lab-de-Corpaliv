package com.example.recuperacion_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Paso 2: el codigo que llego al correo y la contrasena nueva
public record RestablecerClaveRequest(
    @Schema(example = "demo@correo.cl")
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    String email,

    @Schema(example = "123456")
    @NotBlank(message = "El código es obligatorio")
    @Pattern(regexp = "\\d{6}", message = "El código tiene 6 dígitos")
    String codigo,

    @Schema(example = "nueva123")
    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 4, max = 64, message = "La nueva contraseña debe tener entre 4 y 64 caracteres")
    String claveNueva
) {
}
