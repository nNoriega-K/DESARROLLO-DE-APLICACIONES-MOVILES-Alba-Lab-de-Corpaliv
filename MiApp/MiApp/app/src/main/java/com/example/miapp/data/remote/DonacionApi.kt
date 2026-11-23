package com.example.miapp.data.remote

import com.example.miapp.data.model.Donacion
import org.json.JSONArray
import org.json.JSONObject

// donacion-service (a traves del gateway, requiere JWT).
// El servidor sabe de quien es cada donacion por el correo del token:
// cada usuario solo ve y borra las suyas.
class DonacionApi(private val cliente: ApiClient) {

    // POST /donaciones -> 201 con la donacion guardada (id, creadaEn y estado los pone el servidor).
    // NUNCA se envian numero de tarjeta ni CVV.
    fun crear(
        nombre: String,
        correo: String,
        monto: Int,
        ubicacion: String,
        fechaCargo: Long
    ): Donacion {
        val cuerpo = JSONObject()
            .put("nombre", nombre)
            .put("correo", correo)
            .put("monto", monto)
            .put("ubicacion", ubicacion)
            .put("fechaCargo", fechaCargo)
        return donacionDesdeJson(JSONObject(cliente.post("/donaciones", cuerpo)))
    }

    // PUT /donaciones/{id} -> 200 con la donacion cambiada (boton "Editar" del Historial)
    fun actualizar(donacion: Donacion): Donacion {
        val cuerpo = JSONObject()
            .put("nombre", donacion.nombre)
            .put("correo", donacion.correo)
            .put("monto", donacion.monto)
            .put("ubicacion", donacion.ubicacion)
            .put("fechaCargo", donacion.fechaCargo)
        return donacionDesdeJson(JSONObject(cliente.put("/donaciones/${donacion.id}", cuerpo)))
    }

    // GET /donaciones -> las del usuario, mas nuevas primero
    fun listar(): List<Donacion> {
        val arreglo = JSONArray(cliente.get("/donaciones"))
        return (0 until arreglo.length()).map { donacionDesdeJson(arreglo.getJSONObject(it)) }
    }

    // DELETE /donaciones/{id} -> 204
    fun eliminar(id: Long) = cliente.delete("/donaciones/$id")
}

fun donacionDesdeJson(o: JSONObject) = Donacion(
    id = o.getLong("id"),
    nombre = o.getString("nombre"),
    correo = o.getString("correo"),
    monto = o.getInt("monto"),
    ubicacion = o.textoONull("ubicacion") ?: "Sin especificar",
    fechaCargo = o.getLong("fechaCargo"),
    creadaEn = o.largoONull("creadaEn") ?: 0L,
    estado = o.textoONull("estado") ?: "RECIBIDA"
)
