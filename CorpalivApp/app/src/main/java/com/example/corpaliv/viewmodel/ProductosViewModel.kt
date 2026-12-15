package com.example.corpaliv.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.model.Producto
import com.example.corpaliv.data.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

// Descarga el catalogo desde producto-service al abrir Productos (y al presionar "Reintentar")
class ProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ProductoRepository(application)

    private val _estado = MutableStateFlow<EstadoCarga<List<Producto>>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<List<Producto>>> = _estado.asStateFlow()

    // Solo descarga si todavia no hay catalogo (o si la vez anterior fallo)
    fun cargarSiHaceFalta() {
        if (_estado.value !is EstadoCarga.Listo) cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            _estado.value = try {
                EstadoCarga.Listo(repositorio.cargar())
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                EstadoCarga.Error(mensajeDeError(e, "No se pudo cargar el catálogo."))
            }
        }
    }
}
