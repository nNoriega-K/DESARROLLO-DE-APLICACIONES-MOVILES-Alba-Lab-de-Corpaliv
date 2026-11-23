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

// producto-service (a traves del gateway, requiere JWT)
class ProductoApi(private val cliente: ApiClient) {

    fun listar(): List<ProductoRemoto> {
        val arreglo = JSONArray(cliente.get("/productos"))
        return (0 until arreglo.length()).map { productoDesdeJson(arreglo.getJSONObject(it)) }
    }
}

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
