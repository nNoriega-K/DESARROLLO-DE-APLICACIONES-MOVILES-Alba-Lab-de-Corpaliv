package com.example.corpaliv.data.repository

import com.example.corpaliv.data.remote.TipoCambio
import com.example.corpaliv.data.remote.TipoCambioApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

// Guarda el tipo de cambio en memoria por 1 hora: el servicio se actualiza una vez al dia
// y pide no consultarlo mas de una vez por hora (si no, responde 429).
// Donaciones y Carrito comparten el mismo dato.
object TipoCambioRepository {

    private const val DURACION_MS = 60 * 60 * 1000L

    private val api = TipoCambioApi()
    private val candado = Mutex()
    private var guardado: TipoCambio? = null
    private var guardadoEn = 0L

    suspend fun obtener(forzar: Boolean = false): TipoCambio = candado.withLock {
        val actual = guardado
        val vigente = actual != null && System.currentTimeMillis() - guardadoEn < DURACION_MS
        if (actual != null && vigente && !forzar) return@withLock actual

        val nuevo = withContext(Dispatchers.IO) { api.obtener() }
        guardado = nuevo
        guardadoEn = System.currentTimeMillis()
        nuevo
    }
}
