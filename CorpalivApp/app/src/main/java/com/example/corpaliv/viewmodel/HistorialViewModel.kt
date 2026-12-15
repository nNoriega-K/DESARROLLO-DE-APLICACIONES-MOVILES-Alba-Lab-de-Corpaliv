package com.example.corpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.model.Donacion
import com.example.corpaliv.data.model.DonacionErrores
import com.example.corpaliv.data.repository.DonacionRepository
import com.example.corpaliv.data.repository.UbicacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

// Dialogo "Editar donacion": los campos como texto, con sus errores
data class EdicionDonacion(
    val donacion: Donacion,
    val nombre: String = donacion.nombre,
    val correo: String = donacion.correo,
    val monto: String = donacion.monto.toString(),
    val ubicacion: String = donacion.ubicacion,
    val errores: DonacionErrores = DonacionErrores(),
    val guardando: Boolean = false
)

// Historial de donaciones del usuario, descargado desde donacion-service
class HistorialViewModel(
    private val repositorio: DonacionRepository = DonacionRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoCarga<List<Donacion>>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<List<Donacion>>> = _estado.asStateFlow()

    // Error al eliminar o editar (la lista se sigue mostrando)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _edicion = MutableStateFlow<EdicionDonacion?>(null)
    val edicion: StateFlow<EdicionDonacion?> = _edicion.asStateFlow()

    // La pantalla lo llama cada vez que se abre (y con el boton recargar)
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

    // ---- Editar (PUT /donaciones/{id}) ----

    fun empezarEdicion(donacion: Donacion) {
        _edicion.value = EdicionDonacion(donacion)
    }

    fun cancelarEdicion() {
        if (_edicion.value?.guardando == true) return
        _edicion.value = null
    }

    fun editarNombre(valor: String) = _edicion.update { it?.copy(nombre = valor.take(60)) }

    fun editarCorreo(valor: String) = _edicion.update { it?.copy(correo = valor.take(80)) }

    fun editarMonto(valor: String) =
        _edicion.update { it?.copy(monto = valor.filter(Char::isDigit).take(7)) }

    fun editarUbicacion(valor: String) = _edicion.update { it?.copy(ubicacion = valor.take(40)) }

    fun guardarEdicion() {
        val actual = _edicion.value ?: return
        if (actual.guardando) return

        val errores = DonacionValidator.validarEdicion(actual.nombre, actual.correo, actual.monto, actual.ubicacion)
        if (errores.hayErrores) {
            _edicion.value = actual.copy(errores = errores)
            return
        }

        // Se guarda el nombre oficial de la comuna (por si se escribio sin tildes o en minusculas)
        val comuna = UbicacionRepository.encontrarExacta(actual.ubicacion)?.comuna ?: actual.ubicacion
        val cambiada = actual.donacion.copy(
            nombre = actual.nombre.trim(),
            correo = actual.correo.trim(),
            monto = actual.monto.toInt(),
            ubicacion = comuna
        )

        viewModelScope.launch {
            _edicion.value = actual.copy(errores = DonacionErrores(), guardando = true)
            try {
                val guardada = repositorio.actualizar(cambiada)
                val lista = _estado.value
                if (lista is EstadoCarga.Listo) {
                    _estado.value = EstadoCarga.Listo(lista.datos.map { if (it.id == guardada.id) guardada else it })
                }
                _edicion.value = null
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _edicion.update { it?.copy(guardando = false) }
                _mensaje.value = mensajeDeError(e, "No se pudo guardar el cambio.")
            }
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
