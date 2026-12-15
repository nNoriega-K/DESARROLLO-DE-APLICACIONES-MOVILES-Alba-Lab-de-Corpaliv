package com.example.corpaliv.data.model

// Lo que el administrador va escribiendo al crear o editar un producto.
// Todo se guarda como texto; ProductoValidator lo revisa y lo convierte.
data class ProductoForm(
    val nombre: String = "",
    val sku: String = "",
    val precio: String = "",          // solo digitos
    val categoria: String = "",
    val descripcion: String = "",
    val imagen: String = IMAGENES_PRODUCTO.first().archivo,
    val disponibles: String = "",     // vacio = sin control de stock
    val tipoOpcion: String = "",      // ej. "Aroma" (vacio = el producto no tiene opciones)
    val opciones: String = ""         // separadas por coma, ej. "Alba, Vainilla"
)

// Mensaje de error de cada campo (null = el campo esta bien)
data class ProductoErrores(
    val nombre: String? = null,
    val sku: String? = null,
    val precio: String? = null,
    val categoria: String? = null,
    val descripcion: String? = null,
    val disponibles: String? = null,
    val tipoOpcion: String? = null,
    val opciones: String? = null
) {
    val hayErrores: Boolean
        get() = listOf(nombre, sku, precio, categoria, descripcion, disponibles, tipoOpcion, opciones)
            .any { it != null }
}

// Imagenes que trae la app (res/drawable) para elegir en el formulario.
// "archivo" es lo que se guarda en el backend; "nombre" es lo que ve el administrador.
data class ImagenProducto(val archivo: String, val nombre: String)

val IMAGENES_PRODUCTO = listOf(
    ImagenProducto("bolsa_alba_lab", "Foto de la bolsa"),
    ImagenProducto("difusor_colgante", "Foto del difusor"),
    ImagenProducto("logo_voluntario", "Logo de Alba Lab")
)
