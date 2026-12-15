package com.example.corpaliv.viewmodel

import com.example.corpaliv.data.model.ItemCarrito
import com.example.corpaliv.data.model.Producto
import com.example.corpaliv.data.model.claveLinea

// Todas las reglas del carrito viven aqui, separadas de la interfaz y del ViewModel.
// Cada funcion recibe el carrito actual y devuelve uno nuevo (la lista original no se modifica).
// Las lineas se identifican por su "clave": producto + opcion elegida (ver claveLinea).
object CarritoOperaciones {

    // Agrega unidades de un producto. Si esa linea ya estaba en el carrito se suman las cantidades.
    // El limite (stock o tope por compra) cuenta todas las lineas del mismo producto juntas.
    // Si el producto tiene opciones y no se eligio una valida, no se agrega nada.
    fun agregar(
        carrito: List<ItemCarrito>,
        producto: Producto,
        cantidad: Int,
        opcion: String? = null
    ): List<ItemCarrito> {
        if (cantidad < 1 || producto.agotado) return carrito

        val opcionFinal = if (producto.requiereOpcion) opcion else null
        if (producto.requiereOpcion && opcionFinal !in producto.opciones) return carrito

        val libre = producto.maximoPorCompra - cantidadDeProducto(carrito, producto.id)
        if (libre < 1) return carrito
        val sumar = cantidad.coerceAtMost(libre)

        val clave = claveLinea(producto.id, opcionFinal)
        return if (cantidadDe(carrito, clave) == 0) {
            carrito + ItemCarrito(producto, sumar, opcionFinal)
        } else {
            carrito.map { if (it.clave == clave) it.copy(cantidad = it.cantidad + sumar) else it }
        }
    }

    // Deja la cantidad pedida en esa linea, entre 1 y lo maximo que permite el producto
    fun cambiarCantidad(carrito: List<ItemCarrito>, clave: String, nueva: Int): List<ItemCarrito> {
        val linea = carrito.firstOrNull { it.clave == clave } ?: return carrito
        val maximo = maxOf(1, maximoPara(carrito, linea))
        return carrito.map {
            if (it.clave == clave) it.copy(cantidad = nueva.coerceIn(1, maximo)) else it
        }
    }

    // Hasta cuantas unidades puede tener esta linea (descontando las de otras lineas del mismo producto)
    fun maximoPara(carrito: List<ItemCarrito>, item: ItemCarrito): Int =
        item.producto.maximoPorCompra -
                (cantidadDeProducto(carrito, item.producto.id) - item.cantidad)

    fun quitar(carrito: List<ItemCarrito>, clave: String): List<ItemCarrito> =
        carrito.filterNot { it.clave == clave }

    // Unidades de una linea
    fun cantidadDe(carrito: List<ItemCarrito>, clave: String): Int =
        carrito.firstOrNull { it.clave == clave }?.cantidad ?: 0

    // Unidades de un producto sumando todas sus lineas (todos los aromas)
    fun cantidadDeProducto(carrito: List<ItemCarrito>, idProducto: String): Int =
        carrito.filter { it.producto.id == idProducto }.sumOf { it.cantidad }

    fun unidades(carrito: List<ItemCarrito>): Int = carrito.sumOf { it.cantidad }

    fun total(carrito: List<ItemCarrito>): Int = carrito.sumOf { it.subtotal }
}
