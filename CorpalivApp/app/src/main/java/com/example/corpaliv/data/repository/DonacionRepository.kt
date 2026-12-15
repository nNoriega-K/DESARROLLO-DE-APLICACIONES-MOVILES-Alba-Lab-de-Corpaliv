package com.example.corpaliv.data.repository

import com.example.corpaliv.data.model.Donacion
import com.example.corpaliv.data.model.DonacionForm
import com.example.corpaliv.data.remote.Backend
import com.example.corpaliv.data.remote.DonacionApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Unico punto de acceso a las donaciones, que ahora viven en donacion-service.
// Los ViewModels hablan con este repositorio y no con el backend directamente.
// Las llamadas de red se hacen en Dispatchers.IO para no congelar la pantalla.
class DonacionRepository(private val api: DonacionApi = Backend.donaciones) {

    // Solo se envian los datos de la donacion: numero de tarjeta y CVV se descartan aqui.
    suspend fun guardar(form: DonacionForm): Donacion = withContext(Dispatchers.IO) {
        api.crear(
            nombre = form.nombre.trim(),
            correo = form.correo.trim(),
            monto = form.monto.toInt(),
            ubicacion = form.ubicacion,
            fechaCargo = requireNotNull(form.fechaCargo)
        )
    }

    suspend fun listar(): List<Donacion> = withContext(Dispatchers.IO) { api.listar() }

    suspend fun actualizar(donacion: Donacion): Donacion = withContext(Dispatchers.IO) {
        api.actualizar(donacion)
    }

    suspend fun eliminar(donacion: Donacion) = withContext(Dispatchers.IO) {
        api.eliminar(donacion.id)
    }
}
