package com.example.corpaliv.data.model

// "Olvide mi contrasena" tiene dos pasos:
//   Correo: se pide el codigo
//   Codigo: se escribe el codigo que llego al correo y la contrasena nueva
//   Listo:  la contrasena se cambio
enum class PasoRecuperacion { Correo, Codigo, Listo }

data class RecuperarForm(
    val correo: String = "",
    val codigo: String = "",
    val nueva: String = "",
    val confirmacion: String = ""
)

enum class CampoRecuperar { Correo, Codigo, Nueva, Confirmacion }

data class RecuperarErrores(
    val correo: String? = null,
    val codigo: String? = null,
    val nueva: String? = null,
    val confirmacion: String? = null
) {
    val hayErrores: Boolean
        get() = correo != null || codigo != null || nueva != null || confirmacion != null

    fun soloDe(campos: Set<CampoRecuperar>) = RecuperarErrores(
        correo = correo.takeIf { CampoRecuperar.Correo in campos },
        codigo = codigo.takeIf { CampoRecuperar.Codigo in campos },
        nueva = nueva.takeIf { CampoRecuperar.Nueva in campos },
        confirmacion = confirmacion.takeIf { CampoRecuperar.Confirmacion in campos }
    )
}
