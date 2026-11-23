package com.example.miapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.miapp.data.model.Donacion
import com.example.miapp.data.repository.DonacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

// Historial de donaciones del usuario, descargado desde donacion-service
class HistorialViewModel(
    private val repositorio: DonacionRepository = DonacionRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoCarga<List<Donacion>>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<List<Donacion>>> = _estado.asStateFlow()

    // Error al eliminar (la lista se sigue mostrando)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    // La pantalla lo llama cada vez que se abre, asi aparecen las donaciones recien hechas
    fun cargar() {
        viewModelScope.launch {
            // Siempre se parte de cero: si otro usuario inicio sesion, no se ven las donaciones anteriores
            _estado.value = EstadoCarga.Cargando
            _estado.value = try {
                EstadoCarga.Listo(repositorio.listar())
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                EstadoCarga.Error(mensajeDeError(e, "No se pudo cargar el historial."))
            }
        }
    }

    fun eliminar(donacion: Donacion) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(donacion)
                val actual = _estado.value
                if (actual is EstadoCarga.Listo) {
                    _estado.value = EstadoCarga.Listo(actual.datos.filter { it.id != donacion.id })
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _mensaje.value = mensajeDeError(e, "No se pudo eliminar la donación.")
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
