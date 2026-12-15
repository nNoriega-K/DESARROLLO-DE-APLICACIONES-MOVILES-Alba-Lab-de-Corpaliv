package com.example.producto_service.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.producto_service.model.Producto;

// Pruebas simples (sin Spring ni base de datos): conversion entre el modelo y el JSON de la app
class ProductoDTOTest {

    @Test
    void lasOpcionesGuardadasComoTextoSalenComoLista() {
        Producto difusor = new Producto(2L, "N/D", "Difusor Colgante", 7500, "desc", "Bienestar",
                "difusor_colgante", null, "Aroma", "Verbena limón;Coco lavanda;Alba;Vainilla");

        ProductoDTO dto = ProductoDTO.fromModel(difusor);

        assertEquals(List.of("Verbena limón", "Coco lavanda", "Alba", "Vainilla"), dto.getOpciones());
        assertEquals("Aroma", dto.getTipoOpcion());
        assertNull(dto.getDisponibles());
    }

    @Test
    void sinOpcionesLaListaVaVacia() {
        Producto bolsa = new Producto(1L, "B-024", "Bolsa Alba Lab", 4000, "desc", "Otros",
                "bolsa_alba_lab", 5, null, null);

        ProductoDTO dto = ProductoDTO.fromModel(bolsa);

        assertTrue(dto.getOpciones().isEmpty());
        assertEquals(5, dto.getDisponibles());
    }

    @Test
    void laListaDeOpcionesVuelveAGuardarseComoTexto() {
        ProductoDTO dto = ProductoDTO.builder()
                .nombre("Difusor Colgante")
                .precio(7500)
                .opciones(List.of("Alba", "Vainilla"))
                .build();

        assertEquals("Alba;Vainilla", dto.toModel().getOpciones());
    }
}
