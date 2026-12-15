package com.example.donacion_service.dto;

import com.example.donacion_service.model.Donacion;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// JSON de la app. Las reglas son las mismas de DonacionValidator en la app CORPALIV.
// "id", "creadaEn" y "estado" los pone el servidor (solo se usan en la respuesta).
// La tarjeta y el CVV no se reciben: la app no debe enviarlos y, si llegaran, se ignoran.
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonacionDTO {

    @Schema(description = "Lo pone el servidor", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Pattern(regexp = "^[\\p{L}][\\p{L} .'-]*$", message = "El nombre solo puede contener letras")
    @Schema(example = "Ana Perez")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Size(max = 150, message = "El correo es demasiado largo")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Ingresa un correo válido, por ejemplo nombre@correo.cl")
    @Schema(example = "ana@correo.cl")
    private String correo;

    @NotNull(message = "El monto es obligatorio")
    @Min(value = 1000, message = "El monto mínimo es $1.000")
    @Max(value = 1000000, message = "El monto máximo es $1.000.000")
    @Schema(description = "En pesos chilenos, entre 1.000 y 1.000.000", example = "5000")
    private Integer monto;

    @NotBlank(message = "La ubicación es obligatoria")
    @Size(max = 100, message = "La ubicación es demasiado larga")
    @Schema(description = "Ciudad o comuna", example = "Santiago")
    private String ubicacion;

    @NotNull(message = "La fecha del cargo es obligatoria")
    @Positive(message = "La fecha del cargo no es válida")
    @Schema(description = "Fecha del cargo en milisegundos", example = "1800000000000")
    private Long fechaCargo;

    @Schema(description = "Cuando la registro el servidor (milisegundos)", accessMode = Schema.AccessMode.READ_ONLY)
    private Long creadaEn;

    @Schema(description = "Lo pone el servidor", example = "RECIBIDA", accessMode = Schema.AccessMode.READ_ONLY)
    private String estado;

    public Donacion toModel() {
        return new Donacion(id, null, nombre, correo, monto, ubicacion, fechaCargo, creadaEn, estado);
    }

    public static DonacionDTO fromModel(Donacion d) {
        if (d == null) return null;
        return new DonacionDTO(d.getId(), d.getNombre(), d.getCorreo(), d.getMonto(),
                d.getUbicacion(), d.getFechaCargo(), d.getCreadaEn(), d.getEstado());
    }
}
