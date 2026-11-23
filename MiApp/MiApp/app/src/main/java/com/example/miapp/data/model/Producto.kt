package com.example.miapp.data.model

import androidx.annotation.DrawableRes

// Un producto del catalogo de la tienda (por ahora vive en ProductoRepository, no en la base de datos)
data class Producto(
    val id: String,             // identificador interno, unico (se usa en el carrito)
    val sku: String,
    val nombre: String,
    val precio: Int,            // en pesos chilenos
    val descripcion: String,
    val categoria: String,
    @DrawableRes val imagen: Int,
    val disponibles: Int? = null,           // unidades en stock; null = sin control de stock
    val tipoOpcion: String? = null,         // lo que hay que elegir antes de comprar, ej. "Aroma"
    val opciones: List<String> = emptyList()
) {
    // Si el producto tiene opciones (aromas, tallas...), hay que elegir una para añadirlo al carrito
    val requiereOpcion: Boolean get() = opciones.isNotEmpty()

    val agotado: Boolean get() = disponibles != null && disponibles <= 0

    // Lo maximo que se puede llevar en una compra: el stock, o un tope fijo si no hay control de stock
    val maximoPorCompra: Int get() = disponibles ?: LIMITE_SIN_STOCK

    companion object {
        const val LIMITE_SIN_STOCK = 10
    }
}
