package com.example.miapp.data.repository

import com.example.miapp.data.local.DonacionDao
import com.example.miapp.data.model.Donacion
import com.example.miapp.data.model.DonacionForm
import kotlinx.coroutines.flow.Flow

// Unico punto de acceso a las donaciones guardadas.
// Los ViewModels hablan con este repositorio y no con la base de datos directamente.
class DonacionRepository(private val dao: DonacionDao) {

    val donaciones: Flow<List<Donacion>> = dao.observarTodas()

    // Convierte el formulario en una Donacion y la guarda.
    // Solo se copian los datos de la donacion: numero de tarjeta y CVV se descartan aqui.
    suspend fun guardar(form: DonacionForm) {
        dao.insertar(
            Donacion(
                nombre = form.nombre.trim(),
                correo = form.correo.trim(),
                monto = form.monto.toInt(),
                ubicacion = form.ubicacion,
                fechaCargo = requireNotNull(form.fechaCargo),
                creadaEn = System.currentTimeMillis()
            )
        )
    }

    suspend fun eliminar(donacion: Donacion) = dao.eliminar(donacion)
}
