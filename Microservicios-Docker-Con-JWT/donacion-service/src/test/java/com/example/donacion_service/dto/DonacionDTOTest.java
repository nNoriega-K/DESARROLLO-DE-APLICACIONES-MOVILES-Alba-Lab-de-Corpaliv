package com.example.donacion_service.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

// Pruebas simples (sin Spring ni base de datos) de las reglas de la donacion,
// que son las mismas de DonacionValidator en la app.
class DonacionDTOTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private DonacionDTO.DonacionDTOBuilder valida() {
        return DonacionDTO.builder()
                .nombre("Ana Pérez")
                .correo("ana@correo.cl")
                .monto(5000)
                .ubicacion("Santiago")
                .fechaCargo(1_800_000_000_000L);
    }

    @Test
    void unaDonacionCorrectaNoTieneErrores() {
        assertTrue(validator.validate(valida().build()).isEmpty());
    }

    @Test
    void elMontoMinimoEsMilPesos() {
        Set<ConstraintViolation<DonacionDTO>> errores = validator.validate(valida().monto(999).build());
        assertEquals(1, errores.size());
        assertEquals("monto", errores.iterator().next().getPropertyPath().toString());
    }

    @Test
    void elMontoMaximoEsUnMillon() {
        assertEquals(1, validator.validate(valida().monto(1_000_001).build()).size());
        assertTrue(validator.validate(valida().monto(1_000_000).build()).isEmpty());
    }

    @Test
    void elCorreoDebeSerValido() {
        assertEquals(1, validator.validate(valida().correo("ana@").build()).size());
    }

    @Test
    void elNombreSoloAceptaLetras() {
        assertEquals(1, validator.validate(valida().nombre("Ana123").build()).size());
    }

    @Test
    void faltandoTodoSeReportanLosCamposObligatorios() {
        Set<ConstraintViolation<DonacionDTO>> errores = validator.validate(new DonacionDTO());
        // nombre, correo, monto, ubicacion y fechaCargo
        assertEquals(5, errores.stream().map(e -> e.getPropertyPath().toString()).distinct().count());
    }
}
