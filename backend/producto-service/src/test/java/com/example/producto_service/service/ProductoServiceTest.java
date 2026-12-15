package com.example.producto_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.producto_service.dto.ProductoDTO;
import com.example.producto_service.exception.DatosInvalidosException;

// Pruebas simples (sin Spring ni base de datos) de la limpieza y revision de datos antes de guardar
class ProductoServiceTest {

    private ProductoDTO.ProductoDTOBuilder base() {
        return ProductoDTO.builder().nombre("  Taza Alba Lab ").precio(6000).categoria(" Hogar ");
    }

    @Test
    void quitaEspaciosYDejaVaciosComoNull() {
        ProductoDTO limpio = ProductoService.limpiar(base().sku(" ").descripcion("").imagen("  ").build());

        assertEquals("Taza Alba Lab", limpio.getNombre());
        assertEquals("Hogar", limpio.getCategoria());
        assertEquals("N/D", limpio.getSku());
        assertNull(limpio.getDescripcion());
        assertNull(limpio.getImagen());
    }

    @Test
    void lasOpcionesVaciasSeDescartan() {
        ProductoDTO limpio = ProductoService.limpiar(
                base().tipoOpcion("Aroma").opciones(List.of(" Alba ", "", "Vainilla")).build());

        assertEquals(List.of("Alba", "Vainilla"), limpio.getOpciones());
        assertEquals("Alba;Vainilla", limpio.toModel().getOpciones());
    }

    @Test
    void tipoDeOpcionSinOpcionesEsError() {
        assertThrows(DatosInvalidosException.class,
                () -> ProductoService.limpiar(base().tipoOpcion("Aroma").opciones(List.of()).build()));
    }

    @Test
    void opcionesSinTipoEsError() {
        assertThrows(DatosInvalidosException.class,
                () -> ProductoService.limpiar(base().opciones(List.of("Alba")).build()));
    }

    @Test
    void unaOpcionNoPuedeTenerPuntoYComa() {
        assertThrows(DatosInvalidosException.class,
                () -> ProductoService.limpiar(base().tipoOpcion("Aroma").opciones(List.of("A;B")).build()));
    }
}
