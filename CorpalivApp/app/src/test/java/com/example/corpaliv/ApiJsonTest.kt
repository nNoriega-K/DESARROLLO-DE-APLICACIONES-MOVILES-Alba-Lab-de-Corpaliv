package com.example.corpaliv

import com.example.corpaliv.data.remote.ProductoRemoto
import com.example.corpaliv.data.remote.aDonacion
import com.example.corpaliv.data.remote.aDto
import com.example.corpaliv.data.remote.aRemoto
import com.example.corpaliv.data.remote.dto.DonacionDto
import com.example.corpaliv.data.remote.dto.ProductoDto
import com.example.corpaliv.data.remote.mensajeDeError
import com.google.gson.Gson
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Revisa que la app entienda el JSON de producto-service y donacion-service.
// Usa Gson, el mismo conversor que usa Retrofit en la app.
class ApiJsonTest {

    private val gson = Gson()

    @Test
    fun productoConOpcionesYSinStock() {
        val json = """{"id":2,"sku":"N/D","nombre":"Difusor Colgante","precio":7500,
               "descripcion":"Aromatizador","categoria":"Bienestar","imagen":"difusor_colgante",
               "disponibles":null,"tipoOpcion":"Aroma",
               "opciones":["Verbena limón","Coco lavanda","Alba","Vainilla"]}"""
        val p = gson.fromJson(json, ProductoDto::class.java).aRemoto()
        assertEquals(2L, p.id)
        assertEquals(7500, p.precio)
        assertNull(p.disponibles)
        assertEquals("Aroma", p.tipoOpcion)
        assertEquals(4, p.opciones.size)
        assertEquals("difusor_colgante", p.imagen)
    }

    @Test
    fun productoSinOpcionesConStock() {
        val json = """{"id":1,"sku":"B-024","nombre":"Bolsa Alba Lab","precio":4000,"descripcion":"x",
               "categoria":"Otros","imagen":"bolsa_alba_lab","disponibles":5,
               "tipoOpcion":null,"opciones":[]}"""
        val p = gson.fromJson(json, ProductoDto::class.java).aRemoto()
        assertEquals(5, p.disponibles)
        assertNull(p.tipoOpcion)
        assertTrue(p.opciones.isEmpty())
    }

    @Test
    fun donacionDelServidor() {
        val json = """{"id":7,"nombre":"Ana Pérez","correo":"ana@correo.cl","monto":5000,
               "ubicacion":"Santiago","fechaCargo":1800000000000,"creadaEn":1763470000000,
               "estado":"RECIBIDA"}"""
        val d = gson.fromJson(json, DonacionDto::class.java).aDonacion()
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
        val json = JsonParser.parseString(gson.toJson(taza.aDto())).asJsonObject
        assertEquals(6000, json.get("precio").asInt)
        assertFalse(json.has("id"))          // el id va en la ruta (PUT /productos/9)
        assertFalse(json.has("disponibles")) // null = sin control de stock
        assertEquals(0, json.getAsJsonArray("opciones").size())
    }

    @Test
    fun mensajeDeErrorDelServidor() {
        val cuerpo = """{"status":400,"error":"Bad Request","message":"precio: El precio debe ser mayor que 0"}"""
        assertEquals("precio: El precio debe ser mayor que 0", mensajeDeError(400, cuerpo))
        assertEquals("No tienes permiso para hacer esto.", mensajeDeError(403, null))
    }
}
