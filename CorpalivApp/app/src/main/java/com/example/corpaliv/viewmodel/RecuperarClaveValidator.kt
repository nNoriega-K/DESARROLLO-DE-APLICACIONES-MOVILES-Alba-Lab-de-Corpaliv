package com.example.corpaliv.viewmodel

import com.example.corpaliv.data.model.PasoRecuperacion
import com.example.corpaliv.data.model.RecuperarErrores
import com.example.corpaliv.data.model.RecuperarForm

// Reglas de "Olvide mi contrasena", separadas de la interfaz.
// Son las mismas que revisa recuperacion-service.
object RecuperarClaveValidator {

    const val LARGO_CODIGO = 6
    const val CLAVE_MIN = SesionViewModel.CLAVE_MINIMA
    const val CLAVE_MAX = 64

    private val CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val SEIS_DIGITOS = Regex("^\\d{$LARGO_CODIGO}$")

    // Solo se revisan los campos del paso en que esta el usuario
    fun validar(form: RecuperarForm, paso: PasoRecuperacion): RecuperarErrores = when (paso) {
        PasoRecuperacion.Correo -> RecuperarErrores(correo = validarCorreo(form.correo))
        PasoRecuperacion.Codigo -> RecuperarErrores(
            codigo = validarCodigo(form.codigo),
            nueva = validarNueva(form.nueva),
            confirmacion = when {
                form.confirmacion.isEmpty() -> "Repite la nueva contraseña"
                form.confirmacion != form.nueva -> "Las contraseñas no coinciden"
                else -> null
            }
        )
        PasoRecuperacion.Listo -> RecuperarErrores()
    }

    private fun validarCorreo(texto: String): String? {
        val correo = texto.trim()
        return when {
            correo.isEmpty() -> "El correo es obligatorio"
            !CORREO.matches(correo) -> "Ingresa un correo válido, por ejemplo nombre@correo.cl"
            else -> null
        }
    }

    private fun validarCodigo(texto: String): String? {
        val codigo = texto.trim()
        return when {
            codigo.isEmpty() -> "Escribe el código que llegó a tu correo"
            !SEIS_DIGITOS.matches(codigo) -> "El código tiene $LARGO_CODIGO dígitos"
            else -> null
        }
    }

    private fun validarNueva(clave: String): String? = when {
        clave.isEmpty() -> "Ingresa la nueva contraseña"
        clave.length < CLAVE_MIN -> "Debe tener al menos $CLAVE_MIN caracteres"
        clave.length > CLAVE_MAX -> "No puede superar los $CLAVE_MAX caracteres"
        else -> null
    }
}
