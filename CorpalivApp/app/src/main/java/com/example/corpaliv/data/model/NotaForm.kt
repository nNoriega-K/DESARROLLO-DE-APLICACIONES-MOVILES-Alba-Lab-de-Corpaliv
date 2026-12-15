package com.example.corpaliv.data.model

// Lo que el usuario va escribiendo en el formulario
data class NotaForm(
    val titulo: String = "",
    val contenido: String = ""
)

// Cada campo del formulario que puede mostrar un error
enum class CampoNota { Titulo, Contenido }

// Mensaje de error de cada campo (null = el campo esta bien)
data class NotaErrores(
    val titulo: String? = null,
    val contenido: String? = null
) {
    val hayErrores: Boolean get() = titulo != null || contenido != null

    // Deja solo los errores de los campos que el usuario ya toco
    fun soloDe(campos: Set<CampoNota>) = NotaErrores(
        titulo = titulo.takeIf { CampoNota.Titulo in campos },
        contenido = contenido.takeIf { CampoNota.Contenido in campos }
    )
}
