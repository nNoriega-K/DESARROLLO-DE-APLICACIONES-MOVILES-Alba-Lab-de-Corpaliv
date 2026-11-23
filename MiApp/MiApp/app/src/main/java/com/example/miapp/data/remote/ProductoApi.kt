package com.example.miapp.data.remote

import org.json.JSONArray
import org.json.JSONObject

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

// producto-service (a traves del gateway, requiere JWT).
// Ver el catalogo: cualquier usuario. Crear, editar y borrar: solo ADMIN (si no, el servidor responde 403).
class ProductoApi(private val cliente: ApiClient) {

    fun listar(): List<ProductoRemoto> {
        val arreglo = JSONArray(cliente.get("/productos"))
        return (0 until arreglo.length()).map { productoDesdeJson(arreglo.getJSONObject(it)) }
    }

    // POST /productos -> 201 con el producto creado (el id lo pone el servidor)
    fun crear(producto: ProductoRemoto): ProductoRemoto =
        productoDesdeJson(JSONObject(cliente.post("/productos", productoAJson(producto))))

    // PUT /productos/{id} -> 200 con el producto cambiado (404 si ya no existe)
    fun actualizar(producto: ProductoRemoto): ProductoRemoto =
        productoDesdeJson(JSONObject(cliente.put("/productos/${producto.id}", productoAJson(producto))))

    // DELETE /productos/{id} -> 204
    fun eliminar(id: Long) = cliente.delete("/productos/$id")
}

// JSON que espera producto-service (el id va en la ruta, no en el cuerpo)
fun productoAJson(p: ProductoRemoto): JSONObject = JSONObject()
    .put("sku", p.sku)
    .put("nombre", p.nombre)
    .put("precio", p.precio)
    .put("descripcion", p.descripcion)
    .put("categoria", p.categoria)
    .put("imagen", p.imagen)
    .put("disponibles", p.disponibles ?: JSONObject.NULL)
    .put("tipoOpcion", p.tipoOpcion ?: JSONObject.NULL)
    .put("opciones", JSONArray(p.opciones))

fun productoDesdeJson(o: JSONObject): ProductoRemoto {
    val opciones = o.optJSONArray("opciones")
    return ProductoRemoto(
        id = o.getLong("id"),
        sku = o.textoONull("sku") ?: "N/D",
        nombre = o.getString("nombre"),
        precio = o.getInt("precio"),
        descripcion = o.textoONull("descripcion").orEmpty(),
        categoria = o.textoONull("categoria") ?: "Otros",
        imagen = o.textoONull("imagen").orEmpty(),
        disponibles = o.enteroONull("disponibles"),
        tipoOpcion = o.textoONull("tipoOpcion"),
        opciones = if (opciones == null) emptyList()
        else (0 until opciones.length()).map { opciones.getString(it) }
    )
}
