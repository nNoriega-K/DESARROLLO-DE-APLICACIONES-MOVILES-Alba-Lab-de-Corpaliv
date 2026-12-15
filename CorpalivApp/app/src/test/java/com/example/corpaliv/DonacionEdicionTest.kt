package com.example.corpaliv

import com.example.corpaliv.viewmodel.DonacionValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Test

// Reglas del dialogo "Editar donacion" del Historial
class DonacionEdicionTest {

    @Test
    fun datosValidosNoTienenErrores() {
        val errores = DonacionValidator.validarEdicion("Ana Perez", "ana@correo.cl", "5000", "santiago")
        assertFalse(errores.hayErrores)
    }

    @Test
    fun cadaCampoInvalidoMuestraSuError() {
        val errores = DonacionValidator.validarEdicion("An", "malo", "500", "Gotham")
        assertNotNull(errores.nombre)
        assertNotNull(errores.correo)
        assertNotNull(errores.monto)
        assertNotNull(errores.ubicacion)
    }
}
