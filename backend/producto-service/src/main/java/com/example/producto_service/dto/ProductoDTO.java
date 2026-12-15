package com.example.producto_service.dto;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.example.producto_service.model.Producto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// JSON que consume la app. "opciones" viaja como lista; en la base de datos se guarda como texto separado por ";"
// Las reglas son las mismas de ProductoValidator en la app CORPALIV. Los largos calzan con las columnas de la tabla.
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoDTO {
    // Lo pone el servidor: en POST se ignora y en PUT manda el {id} de la ruta
    @Schema(description = "Lo pone el servidor", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Size(max = 50, message = "El SKU puede tener hasta 50 caracteres")
    @Schema(description = "Codigo interno (opcional)", example = "T-001")
    private String sku;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 255, message = "El nombre debe tener entre 3 y 255 caracteres")
    @Schema(example = "Taza Alba Lab")
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que 0")
    @Max(value = 10000000, message = "El precio maximo es $10.000.000")
    @Schema(description = "En pesos chilenos", example = "6000")
    private Integer precio;

    @Size(max = 1000, message = "La descripcion puede tener hasta 1000 caracteres")
    @Schema(example = "Taza de ceramica hecha en el taller")
    private String descripcion;

    @NotBlank(message = "La categoria es obligatoria")
    @Size(max = 100, message = "La categoria puede tener hasta 100 caracteres")
    @Schema(example = "Hogar")
    private String categoria;

    // Nombre de la imagen dentro de la app (res/drawable), ej. "bolsa_alba_lab"
    @Size(max = 100, message = "El nombre de la imagen puede tener hasta 100 caracteres")
    @Schema(description = "Foto de la app: bolsa_alba_lab, difusor_colgante o logo_voluntario", example = "bolsa_alba_lab")
    private String imagen;

    // null = sin control de stock
    @PositiveOrZero(message = "Los disponibles no pueden ser negativos")
    @Schema(description = "null = sin control de stock", example = "10", nullable = true)
    private Integer disponibles;

    @Size(max = 50, message = "El tipo de opcion puede tener hasta 50 caracteres")
    @Schema(description = "Que se elige al comprar (opcional)", example = "Aroma", nullable = true)
    private String tipoOpcion;

    @Schema(description = "Opciones para elegir; obligatorias si hay tipoOpcion", example = "[\"Alba\", \"Vainilla\"]")
    private List<String> opciones;

    private static final String SEPARADOR = ";";

    public Producto toModel() {
        String opcionesTexto = (opciones == null || opciones.isEmpty())
                ? null
                : String.join(SEPARADOR, opciones);
        return new Producto(id, sku, nombre, precio, descripcion, categoria, imagen,
                disponibles, tipoOpcion, opcionesTexto);
    }

    public static ProductoDTO fromModel(Producto p) {
        if (p == null) return null;
        return new ProductoDTO(p.getId(), p.getSku(), p.getNombre(), p.getPrecio(),
                p.getDescripcion(), p.getCategoria(), p.getImagen(), p.getDisponibles(),
                p.getTipoOpcion(), separarOpciones(p.getOpciones()));
    }

    static List<String> separarOpciones(String texto) {
        if (texto == null || texto.isBlank()) return List.of();
        return Arrays.stream(texto.split(SEPARADOR))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
