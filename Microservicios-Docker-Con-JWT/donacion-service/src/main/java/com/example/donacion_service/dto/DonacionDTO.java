package com.example.donacion_service.dto;

import com.example.donacion_service.model.Donacion;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// JSON de la app. Las reglas son las mismas de DonacionValidator en MiApp.
// "id", "creadaEn" y "estado" los pone el servidor (solo se usan en la respuesta).
// La tarjeta y el CVV no se reciben: la app no debe enviarlos y, si llegaran, se ignoran.
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonacionDTO {

    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Pattern(regexp = "^[\\p{L}][\\p{L} .'-]*$", message = "El nombre solo puede contener letras")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Size(max = 150, message = "El correo es demasiado largo")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
            message = "Ingresa un correo válido, por ejemplo nombre@correo.cl")
    private String correo;

    @NotNull(message = "El monto es obligatorio")
    @Min(value = 1000, message = "El monto mínimo es $1.000")
    @Max(value = 1000000, message = "El monto máximo es $1.000.000")
    private Integer monto;

    @NotBlank(message = "La ubicación es obligatoria")
    @Size(max = 100, message = "La ubicación es demasiado larga")
    private String ubicacion;

    @NotNull(message = "La fecha del cargo es obligatoria")
    @Positive(message = "La fecha del cargo no es válida")
    private Long fechaCargo;

    private Long creadaEn;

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
