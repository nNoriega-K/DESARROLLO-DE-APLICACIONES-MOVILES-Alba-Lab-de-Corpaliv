package com.example.corpaliv

import com.example.corpaliv.data.model.Producto
import com.example.corpaliv.viewmodel.CarritoOperaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CarritoOperacionesTest {

    // Producto con stock de 5 unidades y sin opciones
    private val bolsa = Producto(
        id = "bolsa",
        sku = "B-024",
        nombre = "Bolsa Alba Lab",
        precio = 4_000,
        descripcion = "",
        categoria = "Otros",
        imagen = 0,
        disponibles = 5
    )

    // Producto sin control de stock y con aromas para elegir
    private val difusor = Producto(
        id = "difusor",
        sku = "N/D",
        nombre = "Difusor Colgante",
        precio = 7_500,
        descripcion = "",
        categoria = "Bienestar",
        imagen = 0,
        tipoOpcion = "Aroma",
        opciones = listOf("Alba", "Vainilla")
    )

    @Test
    fun agregarProductoNuevo_loDejaEnElCarrito() {
        val carrito = CarritoOperaciones.agregar(emptyList(), bolsa, 2)
        assertEquals(1, carrito.size)
        assertEquals(2, CarritoOperaciones.cantidadDe(carrito, "bolsa"))
        assertEquals(8_000, CarritoOperaciones.total(carrito))
    }

    @Test
    fun agregarDeNuevoElMismoProducto_sumaLasCantidades() {
        val carrito = CarritoOperaciones.agregar(
            CarritoOperaciones.agregar(emptyList(), bolsa, 1), bolsa, 2
        )
        assertEquals(1, carrito.size)
        assertEquals(3, CarritoOperaciones.unidades(carrito))
    }

    @Test
    fun agregar_nuncaPasaDelStock() {
        val carrito = CarritoOperaciones.agregar(
            CarritoOperaciones.agregar(emptyList(), bolsa, 4), bolsa, 4
        )
        assertEquals(5, CarritoOperaciones.cantidadDe(carrito, "bolsa"))
    }

    @Test
    fun agregarCantidadInvalidaOProductoAgotado_noCambiaElCarrito() {
        assertTrue(CarritoOperaciones.agregar(emptyList(), bolsa, 0).isEmpty())
        assertTrue(CarritoOperaciones.agregar(emptyList(), bolsa.copy(disponibles = 0), 1).isEmpty())
    }

    @Test
    fun cambiarCantidad_quedaEntreUnoYElMaximo() {
        val carrito = CarritoOperaciones.agregar(emptyList(), bolsa, 2)
        assertEquals(1, CarritoOperaciones.cantidadDe(CarritoOperaciones.cambiarCantidad(carrito, "bolsa", 0), "bolsa"))
        assertEquals(5, CarritoOperaciones.cantidadDe(CarritoOperaciones.cambiarCantidad(carrito, "bolsa", 99), "bolsa"))
    }

    @Test
    fun quitar_sacaLaLineaDelCarrito() {
        val carrito = CarritoOperaciones.agregar(emptyList(), bolsa, 2)
        val vacio = CarritoOperaciones.quitar(carrito, "bolsa")
        assertTrue(vacio.isEmpty())
        assertEquals(0, CarritoOperaciones.total(vacio))
    }

    @Test
    fun productoConOpciones_noSeAgregaSinElegirUnaOpcionValida() {
        assertTrue(CarritoOperaciones.agregar(emptyList(), difusor, 1).isEmpty())
        assertTrue(CarritoOperaciones.agregar(emptyList(), difusor, 1, "Menta").isEmpty())
    }

    @Test
    fun mismoProductoConOtroAroma_esOtraLinea() {
        var carrito = CarritoOperaciones.agregar(emptyList(), difusor, 1, "Alba")
        carrito = CarritoOperaciones.agregar(carrito, difusor, 2, "Vainilla")
        carrito = CarritoOperaciones.agregar(carrito, difusor, 1, "Alba")

        assertEquals(2, carrito.size)
        assertEquals(2, CarritoOperaciones.cantidadDe(carrito, "difusor|Alba"))
        assertEquals(2, CarritoOperaciones.cantidadDe(carrito, "difusor|Vainilla"))
        assertEquals(4, CarritoOperaciones.cantidadDeProducto(carrito, "difusor"))
        assertEquals(30_000, CarritoOperaciones.total(carrito))
    }

    @Test
    fun productoSinStock_tieneUnTopePorCompraQueCuentaTodosLosAromas() {
        var carrito = CarritoOperaciones.agregar(emptyList(), difusor, 8, "Alba")
        carrito = CarritoOperaciones.agregar(carrito, difusor, 8, "Vainilla")

        assertEquals(Producto.LIMITE_SIN_STOCK, CarritoOperaciones.cantidadDeProducto(carrito, "difusor"))
        // A la linea de Alba le quedan 8 de las 10 permitidas (2 son de Vainilla)
        val alba = carrito.first { it.opcion == "Alba" }
        assertEquals(8, CarritoOperaciones.maximoPara(carrito, alba))
    }
}
