package com.example.corpaliv.viewmodel

import com.example.corpaliv.data.model.ClaveErrores
import com.example.corpaliv.data.model.ClaveForm
import com.example.corpaliv.data.model.PerfilErrores
import com.example.corpaliv.data.model.PerfilForm

// Reglas de la pantalla "Mi perfil", separadas de la interfaz.
// Son las mismas que revisa auth-service (PerfilService), asi el usuario ve el error antes de enviar.
object PerfilValidator {

    const val NOMBRE_MIN = 3
    const val NOMBRE_MAX = 60
    const val TELEFONO_LARGO = 9
    const val CLAVE_MIN = SesionViewModel.CLAVE_MINIMA
    const val CLAVE_MAX = 64

    private val SOLO_LETRAS = Regex("^[\\p{L} '\\-]+$")
    private val CELULAR = Regex("^9\\d{8}$")

    fun validar(form: PerfilForm) = PerfilErrores(
        nombre = validarNombre(form.nombre),
        telefono = validarTelefono(form.telefono)
    )

    fun validar(form: ClaveForm) = ClaveErrores(
        actual = if (form.actual.isEmpty()) "Ingresa tu contraseña actual" else null,
        nueva = validarNueva(form.actual, form.nueva),
        confirmacion = when {
            form.confirmacion.isEmpty() -> "Repite la nueva contraseña"
            form.confirmacion != form.nueva -> "Las contraseñas no coinciden"
            else -> null
        }
    )

    // "Ana   Pérez " -> "Ana Pérez"
    fun limpiarNombre(texto: String): String = texto.trim().replace(Regex("\\s+"), " ")

    // "9 1234-5678" -> "912345678"
    fun limpiarTelefono(texto: String): String = texto.filter { it.isDigit() }

    private fun validarNombre(texto: String): String? {
        val nombre = limpiarNombre(texto)
        return when {
            nombre.isEmpty() -> "El nombre es obligatorio"
            nombre.length < NOMBRE_MIN -> "El nombre debe tener al menos $NOMBRE_MIN letras"
            nombre.length > NOMBRE_MAX -> "El nombre no puede superar los $NOMBRE_MAX caracteres"
            !SOLO_LETRAS.matches(nombre) -> "El nombre solo puede tener letras y espacios"
            else -> null
        }
    }

    // El telefono es opcional: vacio esta bien
    private fun validarTelefono(texto: String): String? {
        if (texto.any { !it.isDigit() && it != ' ' && it != '-' }) {
            return "El teléfono solo puede tener números"
        }
        val telefono = limpiarTelefono(texto)
        return when {
            telefono.isEmpty() -> null
            !CELULAR.matches(telefono) -> "Debe tener $TELEFONO_LARGO dígitos y empezar con 9 (ej. 912345678)"
            else -> null
        }
    }

    private fun validarNueva(actual: String, nueva: String): String? = when {
        nueva.isEmpty() -> "Ingresa la nueva contraseña"
        nueva.length < CLAVE_MIN -> "Debe tener al menos $CLAVE_MIN caracteres"
        nueva.length > CLAVE_MAX -> "No puede superar los $CLAVE_MAX caracteres"
        nueva == actual -> "Debe ser distinta de la contraseña actual"
        else -> null
    }
}
