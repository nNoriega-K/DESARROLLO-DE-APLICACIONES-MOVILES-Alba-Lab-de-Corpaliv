package com.example.corpaliv.data.model

// ---------- Datos del perfil (nombre y telefono) ----------

// Lo que el usuario va escribiendo en "Mis datos"
data class PerfilForm(
    val nombre: String = "",
    val telefono: String = ""
)

enum class CampoPerfil { Nombre, Telefono }

// Mensaje de error de cada campo (null = el campo esta bien)
data class PerfilErrores(
    val nombre: String? = null,
    val telefono: String? = null
) {
    val hayErrores: Boolean get() = nombre != null || telefono != null

    // Deja solo los errores de los campos que el usuario ya toco
    fun soloDe(campos: Set<CampoPerfil>) = PerfilErrores(
        nombre = nombre.takeIf { CampoPerfil.Nombre in campos },
        telefono = telefono.takeIf { CampoPerfil.Telefono in campos }
    )
}

// ---------- Cambio de contrasena ----------

data class ClaveForm(
    val actual: String = "",
    val nueva: String = "",
    val confirmacion: String = ""
)

enum class CampoClave { Actual, Nueva, Confirmacion }

data class ClaveErrores(
    val actual: String? = null,
    val nueva: String? = null,
    val confirmacion: String? = null
) {
    val hayErrores: Boolean get() = actual != null || nueva != null || confirmacion != null

    fun soloDe(campos: Set<CampoClave>) = ClaveErrores(
        actual = actual.takeIf { CampoClave.Actual in campos },
        nueva = nueva.takeIf { CampoClave.Nueva in campos },
        confirmacion = confirmacion.takeIf { CampoClave.Confirmacion in campos }
    )
}
