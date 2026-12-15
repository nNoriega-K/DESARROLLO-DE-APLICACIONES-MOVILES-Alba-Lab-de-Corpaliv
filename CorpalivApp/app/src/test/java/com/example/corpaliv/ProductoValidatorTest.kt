package com.example.corpaliv

import com.example.corpaliv.data.model.ProductoForm
import com.example.corpaliv.data.remote.ProductoRemoto
import com.example.corpaliv.viewmodel.ProductoValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Reglas del formulario de "Administrar productos" (las mismas que revisa producto-service)
class ProductoValidatorTest {

    private val valido = ProductoForm(
        nombre = "Taza Alba Lab",
        precio = "6000",
        categoria = "Hogar",
        imagen = "bolsa_alba_lab"
    )

    @Test
    fun formularioCompletoNoTieneErrores() {
        assertFalse(ProductoValidator.validar(valido).hayErrores)
    }

    @Test
    fun nombreCortoOVacioEsError() {
        assertNotNull(ProductoValidator.validar(valido.copy(nombre = "")).nombre)
        assertNotNull(ProductoValidator.validar(valido.copy(nombre = "Ta")).nombre)
    }

    @Test
    fun precioDebeSerMayorQueCeroYNoPasarseDelMaximo() {
        assertNotNull(ProductoValidator.validar(valido.copy(precio = "")).precio)
        assertNotNull(ProductoValidator.validar(valido.copy(precio = "0")).precio)
        assertNotNull(ProductoValidator.validar(valido.copy(precio = "10000001")).precio)
        assertNull(ProductoValidator.validar(valido.copy(precio = "10000000")).precio)
    }

    @Test
    fun categoriaEsObligatoria() {
        assertNotNull(ProductoValidator.validar(valido.copy(categoria = "  ")).categoria)
    }

    @Test
    fun disponiblesVacioSignificaSinControlDeStock() {
        assertNull(ProductoValidator.validar(valido.copy(disponibles = "")).disponibles)
        assertNull(ProductoValidator.aRemoto(valido.copy(disponibles = "")).disponibles)
        assertEquals(5, ProductoValidator.aRemoto(valido.copy(disponibles = "5")).disponibles)
    }

    @Test
    fun tipoDeOpcionPideAlMenosUnaOpcion() {
        val sinOpciones = ProductoValidator.validar(valido.copy(tipoOpcion = "Aroma", opciones = " , "))
        assertNotNull(sinOpciones.opciones)

        val sinTipo = ProductoValidator.validar(valido.copy(opciones = "Alba"))
        assertNotNull(sinTipo.tipoOpcion)
    }

    @Test
    fun lasOpcionesSeSeparanPorComa() {
        assertEquals(listOf("Alba", "Vainilla", "Coco"), ProductoValidator.separarOpciones("Alba, Vainilla ,, Coco"))
    }

    @Test
    fun formularioAProductoYDeVuelta() {
        val form = valido.copy(sku = " ", descripcion = " Ceramica ", tipoOpcion = "Color", opciones = "Azul, Rojo")
        val remoto = ProductoValidator.aRemoto(form, id = 9)

        assertEquals(9L, remoto.id)
        assertEquals("N/D", remoto.sku)
        assertEquals("Ceramica", remoto.descripcion)
        assertEquals(listOf("Azul", "Rojo"), remoto.opciones)

        val deVuelta = ProductoValidator.aFormulario(remoto)
        assertEquals("", deVuelta.sku)
        assertEquals("Azul, Rojo", deVuelta.opciones)
        assertEquals("6000", deVuelta.precio)
    }

    @Test
    fun productoSinOpcionesQuedaSinTipo() {
        val remoto: ProductoRemoto = ProductoValidator.aRemoto(valido)
        assertNull(remoto.tipoOpcion)
        assertTrue(remoto.opciones.isEmpty())
    }
}
