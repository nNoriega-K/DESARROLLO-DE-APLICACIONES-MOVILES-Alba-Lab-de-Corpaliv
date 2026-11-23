package com.example.miapp

import com.example.miapp.data.remote.ProductoRemoto
import com.example.miapp.data.remote.donacionDesdeJson
import com.example.miapp.data.remote.productoAJson
import com.example.miapp.data.remote.productoDesdeJson
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Revisa que la app entienda el JSON tal como lo envian producto-service y donacion-service
class ApiJsonTest {

    @Test
    fun productoConOpcionesYSinStock() {
        val json = JSONObject(
            """{"id":2,"sku":"N/D","nombre":"Difusor Colgante","precio":7500,
               "descripcion":"Aromatizador","categoria":"Bienestar","imagen":"difusor_colgante",
               "disponibles":null,"tipoOpcion":"Aroma",
               "opciones":["Verbena limón","Coco lavanda","Alba","Vainilla"]}"""
        )
        val p = productoDesdeJson(json)
        assertEquals(2L, p.id)
        assertEquals(7500, p.precio)
        assertNull(p.disponibles)
        assertEquals("Aroma", p.tipoOpcion)
        assertEquals(4, p.opciones.size)
        assertEquals("difusor_colgante", p.imagen)
    }

    @Test
    fun productoSinOpcionesConStock() {
        val json = JSONObject(
            """{"id":1,"sku":"B-024","nombre":"Bolsa Alba Lab","precio":4000,"descripcion":"x",
               "categoria":"Otros","imagen":"bolsa_alba_lab","disponibles":5,
               "tipoOpcion":null,"opciones":[]}"""
        )
        val p = productoDesdeJson(json)
        assertEquals(5, p.disponibles)
        assertNull(p.tipoOpcion) // no debe quedar el texto "null"
        assertTrue(p.opciones.isEmpty())
    }

    @Test
    fun donacionDelServidor() {
        val json = JSONObject(
            """{"id":7,"nombre":"Ana Pérez","correo":"ana@correo.cl","monto":5000,
               "ubicacion":"Santiago","fechaCargo":1800000000000,"creadaEn":1763470000000,
               "estado":"RECIBIDA"}"""
        )
        val d = donacionDesdeJson(json)
        assertEquals(7L, d.id)
        assertEquals(5000, d.monto)
        assertEquals("Santiago", d.ubicacion)
        assertEquals(1800000000000L, d.fechaCargo)
        assertEquals("RECIBIDA", d.estado)
    }

    @Test
    fun productoParaEnviarAlServidor() {
        val taza = ProductoRemoto(
            id = 9, sku = "T-001", nombre = "Taza", precio = 6000, descripcion = "Ceramica",
            categoria = "Hogar", imagen = "bolsa_alba_lab", disponibles = null,
            tipoOpcion = null, opciones = emptyList()
        )
        val json = productoAJson(taza)
        assertEquals(6000, json.getInt("precio"))
        assertTrue(json.isNull("disponibles")) // null de verdad: sin control de stock
        assertTrue(json.isNull("tipoOpcion"))
        assertEquals(0, json.getJSONArray("opciones").length())
        assertTrue(!json.has("id")) // el id va en la ruta (PUT /productos/9)
    }
}
