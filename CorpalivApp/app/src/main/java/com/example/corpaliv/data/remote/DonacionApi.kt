package com.example.corpaliv.data.remote

import com.example.corpaliv.data.model.Donacion
import com.example.corpaliv.data.remote.dto.DonacionDto

// donacion-service (a traves del gateway, requiere JWT) usando Retrofit (DonacionService).
// El servidor sabe de quien es cada donacion por el correo del token:
// cada usuario solo ve, edita y borra las suyas.
class DonacionApi(private val servicio: DonacionService = RetrofitService.donaciones) {

    // POST /donaciones -> 201 con la donacion guardada (id, creadaEn y estado los pone el servidor).
    // NUNCA se envian numero de tarjeta ni CVV.
    suspend fun crear(
        nombre: String,
        correo: String,
        monto: Int,
        ubicacion: String,
        fechaCargo: Long
    ): Donacion {
        val cuerpo = DonacionDto(
            nombre = nombre, correo = correo, monto = monto,
            ubicacion = ubicacion, fechaCargo = fechaCargo
        )
        return llamarApi { servicio.crear(cuerpo) }.aDonacion()
    }

    // GET /donaciones -> las del usuario, mas nuevas primero
    suspend fun listar(): List<Donacion> = llamarApi { servicio.listar() }.map { it.aDonacion() }

    // PUT /donaciones/{id} -> 200 con la donacion cambiada (boton "Editar" del Historial)
    suspend fun actualizar(donacion: Donacion): Donacion {
        val cuerpo = DonacionDto(
            nombre = donacion.nombre, correo = donacion.correo, monto = donacion.monto,
            ubicacion = donacion.ubicacion, fechaCargo = donacion.fechaCargo
        )
        return llamarApi { servicio.actualizar(donacion.id, cuerpo) }.aDonacion()
    }

    // DELETE /donaciones/{id} -> 204
    suspend fun eliminar(id: Long) = llamarApi { servicio.eliminar(id) }
}

// JSON del servidor -> modelo de la app
fun DonacionDto.aDonacion() = Donacion(
    id = id ?: 0,
    nombre = nombre.orEmpty(),
    correo = correo.orEmpty(),
    monto = monto ?: 0,
    ubicacion = ubicacion ?: "Sin especificar",
    fechaCargo = fechaCargo ?: 0L,
    creadaEn = creadaEn ?: 0L,
    estado = estado ?: "RECIBIDA"
)
