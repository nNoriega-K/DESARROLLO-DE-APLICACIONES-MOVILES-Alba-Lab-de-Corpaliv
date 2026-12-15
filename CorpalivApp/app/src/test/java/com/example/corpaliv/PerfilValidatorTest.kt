package com.example.corpaliv

import com.example.corpaliv.data.model.ClaveForm
import com.example.corpaliv.data.model.PerfilForm
import com.example.corpaliv.viewmodel.PerfilValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Reglas de la pantalla "Mi perfil" (JUnit, sin Android ni servidor)
class PerfilValidatorTest {

    @Test
    fun datosCorrectosNoTienenErrores() {
        val errores = PerfilValidator.validar(PerfilForm(nombre = "Ana Pérez", telefono = "912345678"))
        assertFalse(errores.hayErrores)
    }

    @Test
    fun telefonoVacioEsValidoPorqueEsOpcional() {
        assertNull(PerfilValidator.validar(PerfilForm(nombre = "Ana", telefono = "")).telefono)
    }

    @Test
    fun nombreVacioOCortoEsError() {
        assertEquals("El nombre es obligatorio", PerfilValidator.validar(PerfilForm(nombre = "   ")).nombre)
        assertEquals(
            "El nombre debe tener al menos 3 letras",
            PerfilValidator.validar(PerfilForm(nombre = "Al")).nombre
        )
    }

    @Test
    fun nombreConNumerosEsError() {
        assertEquals(
            "El nombre solo puede tener letras y espacios",
            PerfilValidator.validar(PerfilForm(nombre = "Ana123")).nombre
        )
    }

    @Test
    fun telefonoQueNoEsCelularChilenoEsError() {
        assertNotNull(PerfilValidator.validar(PerfilForm(nombre = "Ana", telefono = "812345678")).telefono)
        assertNotNull(PerfilValidator.validar(PerfilForm(nombre = "Ana", telefono = "91234")).telefono)
        assertEquals(
            "El teléfono solo puede tener números",
            PerfilValidator.validar(PerfilForm(nombre = "Ana", telefono = "9abc")).telefono
        )
    }

    @Test
    fun telefonoConEspaciosYGuionSeAcepta() {
        assertNull(PerfilValidator.validar(PerfilForm(nombre = "Ana", telefono = "9 1234-5678")).telefono)
        assertEquals("912345678", PerfilValidator.limpiarTelefono("9 1234-5678"))
    }

    @Test
    fun limpiarNombreQuitaEspaciosDeMas() {
        assertEquals("Ana Pérez", PerfilValidator.limpiarNombre("  Ana    Pérez "))
    }

    @Test
    fun cambioDeClaveCorrectoNoTieneErrores() {
        val errores = PerfilValidator.validar(ClaveForm(actual = "1234", nueva = "nueva123", confirmacion = "nueva123"))
        assertFalse(errores.hayErrores)
    }

    @Test
    fun confirmacionDistintaEsError() {
        val errores = PerfilValidator.validar(ClaveForm(actual = "1234", nueva = "nueva123", confirmacion = "otra123"))
        assertEquals("Las contraseñas no coinciden", errores.confirmacion)
    }

    @Test
    fun nuevaIgualALaActualOCortaEsError() {
        assertEquals(
            "Debe ser distinta de la contraseña actual",
            PerfilValidator.validar(ClaveForm(actual = "1234", nueva = "1234", confirmacion = "1234")).nueva
        )
        assertEquals(
            "Debe tener al menos 4 caracteres",
            PerfilValidator.validar(ClaveForm(actual = "1234", nueva = "ab", confirmacion = "ab")).nueva
        )
    }

    @Test
    fun formularioDeClaveVacioMarcaLosTresCampos() {
        val errores = PerfilValidator.validar(ClaveForm())
        assertTrue(errores.actual != null && errores.nueva != null && errores.confirmacion != null)
    }
}
