package com.example.corpaliv.data.model

// Identifica una linea del carrito: el mismo producto con otro aroma es otra linea
fun claveLinea(idProducto: String, opcion: String?): String =
    if (opcion == null) idProducto else "$idProducto|$opcion"

// Un producto dentro del carrito, con la cantidad que se quiere comprar
// y la opcion elegida (por ejemplo el aroma), si el producto tiene opciones.
data class ItemCarrito(
    val producto: Producto,
    val cantidad: Int,
    val opcion: String? = null
) {
    val clave: String get() = claveLinea(producto.id, opcion)
    val subtotal: Int get() = producto.precio * cantidad
}

// Aviso que aparece al presionar "Añadir al carrito"
data class AvisoAgregado(
    val nombre: String,
    val cantidad: Int
)

// Resumen que se muestra al terminar la compra simulada
data class CompraConfirmada(
    val unidades: Int,
    val total: Int
)
