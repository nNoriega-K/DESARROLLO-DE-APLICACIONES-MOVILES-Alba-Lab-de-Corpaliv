package com.example.producto_service.dto;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.example.producto_service.model.Producto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// JSON que consume la app. "opciones" viaja como lista; en la base de datos se guarda como texto separado por ";"
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductoDTO {
    private Long id;
    private String sku;
    private String nombre;
    private Integer precio;
    private String descripcion;
    private String categoria;
    private String imagen;
    private Integer disponibles;
    private String tipoOpcion;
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
