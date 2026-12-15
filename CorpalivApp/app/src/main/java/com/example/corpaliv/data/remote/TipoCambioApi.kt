package com.example.corpaliv.data.remote

import com.example.corpaliv.data.remote.dto.TipoCambioResponse

// API EXTERNA (no es un microservicio propio): ExchangeRate-API, acceso abierto sin clave.
//   GET https://open.er-api.com/v6/latest/CLP  ->  cuanto vale 1 peso chileno en cada moneda.
// Se llama con Retrofit (TipoCambioService) DIRECTO desde la app, sin pasar por el api-gateway
// y SIN enviar el JWT (el token de nuestros microservicios nunca debe salir hacia un tercero).
// Condiciones del servicio: mostrar "Tasas por ExchangeRate-API" y no consultar mas de una vez por hora.
object TipoCambioConfig {
    const val MONEDA_BASE = "CLP"
    const val URL_ATRIBUCION = "https://www.exchangerate-api.com"
}

// 1 CLP = usd dolares y eur euros. "actualizado" en milisegundos.
data class TipoCambio(
    val usd: Double,
    val eur: Double,
    val actualizado: Long
)

class TipoCambioApi(private val servicio: TipoCambioService = RetrofitService.tipoCambio) {

    suspend fun obtener(): TipoCambio =
        tipoCambioDesde(llamarApi { servicio.ultimasTasas(TipoCambioConfig.MONEDA_BASE) })
}

// Respuesta de la API -> lo que usa la app (solo dolar y euro)
fun tipoCambioDesde(r: TipoCambioResponse): TipoCambio {
    if (r.result != "success") {
        throw ApiException(502, "El servicio de tipo de cambio no respondió bien.")
    }
    val usd = r.rates?.get("USD")
    val eur = r.rates?.get("EUR")
    if (usd == null || eur == null || usd <= 0 || eur <= 0) {
        throw ApiException(502, "El servicio de tipo de cambio no trae dólar o euro.")
    }
    return TipoCambio(usd = usd, eur = eur, actualizado = (r.actualizadoUnix ?: 0L) * 1000)
}
