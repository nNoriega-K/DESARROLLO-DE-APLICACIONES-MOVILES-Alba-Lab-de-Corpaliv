package com.example.corpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.model.AvisoAgregado
import com.example.corpaliv.data.model.CompraConfirmada
import com.example.corpaliv.data.model.ItemCarrito
import com.example.corpaliv.data.model.Producto
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Un solo CarritoViewModel para toda la app: Productos, Carrito y la barra superior
// piden el mismo (viewModel() entrega el de la Activity), asi comparten el carrito.
// El carrito vive en memoria: se vacia si se cierra la app.
class CarritoViewModel : ViewModel() {

    private val _items = MutableStateFlow<List<ItemCarrito>>(emptyList())
    val items: StateFlow<List<ItemCarrito>> = _items.asStateFlow()

    // Cantidad total de unidades (es el numerito del icono del carrito)
    val unidades: StateFlow<Int> = _items
        .map { CarritoOperaciones.unidades(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val total: StateFlow<Int> = _items
        .map { CarritoOperaciones.total(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _avisoAgregado = MutableStateFlow<AvisoAgregado?>(null)
    val avisoAgregado: StateFlow<AvisoAgregado?> = _avisoAgregado.asStateFlow()

    private val _procesando = MutableStateFlow(false)
    val procesando: StateFlow<Boolean> = _procesando.asStateFlow()

    private val _compraConfirmada = MutableStateFlow<CompraConfirmada?>(null)
    val compraConfirmada: StateFlow<CompraConfirmada?> = _compraConfirmada.asStateFlow()

    // "Añadir al carrito": suma al carrito y muestra el aviso con la opcion de ir a pagar.
    // "opcion" es el aroma (u otra eleccion) cuando el producto la tiene.
    fun agregar(producto: Producto, cantidad: Int, opcion: String? = null) {
        val antes = CarritoOperaciones.cantidadDeProducto(_items.value, producto.id)
        _items.update { CarritoOperaciones.agregar(it, producto, cantidad, opcion) }
        val agregadas = CarritoOperaciones.cantidadDeProducto(_items.value, producto.id) - antes
        if (agregadas > 0) {
            val nombre = if (opcion != null && producto.requiereOpcion) {
                "${producto.nombre} (${opcion})"
            } else {
                producto.nombre
            }
            _avisoAgregado.value = AvisoAgregado(nombre = nombre, cantidad = agregadas)
        }
    }

    fun cambiarCantidad(clave: String, nueva: Int) =
        _items.update { CarritoOperaciones.cambiarCantidad(it, clave, nueva) }

    fun quitar(clave: String) = _items.update { CarritoOperaciones.quitar(it, clave) }

    fun cerrarAviso() {
        _avisoAgregado.value = null
    }

    // "Pasar a comprar": simula el pago y vacia el carrito. No hay ningun cobro real.
    fun comprar() {
        if (_procesando.value || _items.value.isEmpty()) return

        viewModelScope.launch {
            _procesando.value = true
            try {
                delay(1_500) // Simula el procesamiento del pago
                val carrito = _items.value
                _compraConfirmada.value = CompraConfirmada(
                    unidades = CarritoOperaciones.unidades(carrito),
                    total = CarritoOperaciones.total(carrito)
                )
                _items.value = emptyList()
            } finally {
                _procesando.value = false
            }
        }
    }

    fun cerrarCompra() {
        _compraConfirmada.value = null
    }
}
