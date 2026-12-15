package com.example.corpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.remote.ApiException
import com.example.corpaliv.data.remote.TipoCambio
import com.example.corpaliv.data.repository.TipoCambioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

// Tipo de cambio de la API externa (ExchangeRate-API), compartido por Donaciones y Carrito.
// Si falla (sin internet, servicio caido), la pantalla sigue funcionando: solo no muestra la equivalencia.
class TipoCambioViewModel : ViewModel() {

    private val _estado = MutableStateFlow<EstadoCarga<TipoCambio>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<TipoCambio>> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar(forzar: Boolean = false) {
        viewModelScope.launch {
            if (_estado.value !is EstadoCarga.Listo) _estado.value = EstadoCarga.Cargando
            _estado.value = try {
                EstadoCarga.Listo(TipoCambioRepository.obtener(forzar))
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                EstadoCarga.Error(
                    if (e is ApiException && e.codigo == 429) {
                        "Demasiadas consultas al tipo de cambio. Intenta en unos minutos."
                    } else {
                        "No se pudo obtener el tipo de cambio."
                    }
                )
            }
        }
    }
}
