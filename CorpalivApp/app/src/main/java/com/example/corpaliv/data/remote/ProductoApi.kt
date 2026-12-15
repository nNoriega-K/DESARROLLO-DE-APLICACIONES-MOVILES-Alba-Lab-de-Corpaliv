package com.example.corpaliv.data.remote

import com.example.corpaliv.data.remote.dto.ProductoDto

// Producto tal como lo entrega producto-service. "imagen" es el NOMBRE del drawable
// (ej. "bolsa_alba_lab"); ProductoRepository lo convierte en la imagen de la app.
data class ProductoRemoto(
    val id: Long,
    val sku: String,
    val nombre: String,
    val precio: Int,
    val descripcion: String,
    val categoria: String,
    val imagen: String,
    val disponibles: Int?,
    val tipoOpcion: String?,
    val opciones: List<String>
)

// producto-service (a traves del gateway, requiere JWT) usando Retrofit (ProductoService).
// Ver el catalogo: cualquier usuario. Crear, editar y borrar: solo ADMIN (si no, el servidor responde 403).
class ProductoApi(private val servicio: ProductoService = RetrofitService.productos) {

    suspend fun listar(): List<ProductoRemoto> =
        llamarApi { servicio.listar() }.map { it.aRemoto() }

    // POST /productos -> 201 con el producto creado (el id lo pone el servidor)
    suspend fun crear(producto: ProductoRemoto): ProductoRemoto =
        llamarApi { servicio.crear(producto.aDto()) }.aRemoto()

    // PUT /productos/{id} -> 200 con el producto cambiado (404 si ya no existe)
    suspend fun actualizar(producto: ProductoRemoto): ProductoRemoto =
        llamarApi { servicio.actualizar(producto.id, producto.aDto()) }.aRemoto()

    // DELETE /productos/{id} -> 204
    suspend fun eliminar(id: Long) = llamarApi { servicio.eliminar(id) }
}

// JSON del servidor -> modelo de la app (con valores por defecto si falta algo)
fun ProductoDto.aRemoto() = ProductoRemoto(
    id = id ?: 0,
    sku = sku ?: "N/D",
    nombre = nombre.orEmpty(),
    precio = precio ?: 0,
    descripcion = descripcion.orEmpty(),
    categoria = categoria ?: "Otros",
    imagen = imagen.orEmpty(),
    disponibles = disponibles,
    tipoOpcion = tipoOpcion?.takeIf { it.isNotBlank() },
    opciones = opciones.orEmpty()
)

// Modelo de la app -> JSON para enviar (el id va en la ruta, no en el cuerpo)
fun ProductoRemoto.aDto() = ProductoDto(
    sku = sku,
    nombre = nombre,
    precio = precio,
    descripcion = descripcion,
    categoria = categoria,
    imagen = imagen,
    disponibles = disponibles,
    tipoOpcion = tipoOpcion,
    opciones = opciones
)
