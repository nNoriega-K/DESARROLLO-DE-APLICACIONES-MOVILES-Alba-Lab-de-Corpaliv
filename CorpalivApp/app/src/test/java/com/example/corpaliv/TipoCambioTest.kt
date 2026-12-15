package com.example.corpaliv

import com.example.corpaliv.data.remote.ApiException
import com.example.corpaliv.data.remote.dto.TipoCambioResponse
import com.example.corpaliv.data.remote.tipoCambioDesde
import com.example.corpaliv.util.Conversor
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// API externa de tipo de cambio (ExchangeRate-API): lectura del JSON con Gson y conversion de pesos
class TipoCambioTest {

    // Formato real de https://open.er-api.com/v6/latest/CLP (resumido)
    private val respuesta = """
        {"result":"success","provider":"https://www.exchangerate-api.com",
         "time_last_update_unix":1763683351,"time_next_update_unix":1763770501,
         "base_code":"CLP","rates":{"CLP":1,"USD":0.001064,"EUR":0.000921,"ARS":1.52}}
    """

    private fun leer(json: String) = Gson().fromJson(json, TipoCambioResponse::class.java)

    @Test
    fun leeDolarEuroYFecha() {
        val t = tipoCambioDesde(leer(respuesta))
        assertEquals(0.001064, t.usd, 1e-9)
        assertEquals(0.000921, t.eur, 1e-9)
        assertEquals(1763683351000L, t.actualizado) // segundos -> milisegundos
    }

    @Test
    fun respuestaDeErrorLanzaExcepcion() {
        try {
            tipoCambioDesde(leer("""{"result":"error","error-type":"unsupported-code"}"""))
            throw AssertionError("debia fallar")
        } catch (e: ApiException) {
            assertEquals(502, e.codigo)
        }
    }

    @Test
    fun sinDolarLanzaExcepcion() {
        try {
            tipoCambioDesde(leer("""{"result":"success","rates":{"EUR":0.0009}}"""))
            throw AssertionError("debia fallar")
        } catch (e: ApiException) {
            assertTrue(e.message!!.contains("dólar"))
        }
    }

    @Test
    fun convierteYFormateaEnEstiloChileno() {
        val t = tipoCambioDesde(leer(respuesta))
        assertEquals(5.32, Conversor.convertir(5000, t.usd), 1e-9)
        assertEquals("US$5,32", Conversor.dolares(Conversor.convertir(5000, t.usd)))
        assertEquals("€4,61", Conversor.euros(Conversor.convertir(5000, t.eur)))
        assertEquals("US$1.064,00", Conversor.dolares(Conversor.convertir(1_000_000, t.usd)))
    }
}
