package com.example.corpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.model.CampoClave
import com.example.corpaliv.data.model.CampoPerfil
import com.example.corpaliv.data.model.ClaveErrores
import com.example.corpaliv.data.model.ClaveForm
import com.example.corpaliv.data.model.PerfilErrores
import com.example.corpaliv.data.model.PerfilForm
import com.example.corpaliv.data.remote.AuthApi
import com.example.corpaliv.data.remote.Backend
import com.example.corpaliv.data.remote.Perfil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

// Pantalla "Mi perfil": carga los datos desde auth-service (GET /auth/perfil),
// guarda nombre y telefono (PUT /auth/perfil) y cambia la contrasena (PUT /auth/perfil/clave).
// Las reglas estan en PerfilValidator; aqui solo se maneja el estado.
// Retrofit ya ejecuta las llamadas "suspend" fuera del hilo principal.
class PerfilViewModel(
    private val api: AuthApi = Backend.auth
) : ViewModel() {

    // ---- Perfil que viene del servidor ----
    private val _estado = MutableStateFlow<EstadoCarga<Perfil>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<Perfil>> = _estado.asStateFlow()

    // ---- Formulario "Mis datos" ----
    private val _form = MutableStateFlow(PerfilForm())
    val form: StateFlow<PerfilForm> = _form.asStateFlow()

    private val _tocados = MutableStateFlow<Set<CampoPerfil>>(emptySet())

    // Se recalculan solos al escribir: el error desaparece apenas se corrige el campo
    val errores: StateFlow<PerfilErrores> = combine(_form, _tocados) { datos, tocados ->
        PerfilValidator.validar(datos).soloDe(tocados)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, PerfilErrores())

    private val _guardandoDatos = MutableStateFlow(false)
    val guardandoDatos: StateFlow<Boolean> = _guardandoDatos.asStateFlow()

    // Error que devolvio el servidor al guardar los datos (sin conexion, 400, etc.)
    private val _errorDatos = MutableStateFlow<String?>(null)
    val errorDatos: StateFlow<String?> = _errorDatos.asStateFlow()

    // ---- Formulario "Cambiar contrasena" ----
    private val _claveForm = MutableStateFlow(ClaveForm())
    val claveForm: StateFlow<ClaveForm> = _claveForm.asStateFlow()

    private val _clavesTocadas = MutableStateFlow<Set<CampoClave>>(emptySet())

    val erroresClave: StateFlow<ClaveErrores> = combine(_claveForm, _clavesTocadas) { datos, tocados ->
        PerfilValidator.validar(datos).soloDe(tocados)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ClaveErrores())

    private val _cambiandoClave = MutableStateFlow(false)
    val cambiandoClave: StateFlow<Boolean> = _cambiandoClave.asStateFlow()

    private val _errorClave = MutableStateFlow<String?>(null)
    val errorClave: StateFlow<String?> = _errorClave.asStateFlow()

    // ---- Mensaje de exito (se muestra en un Snackbar) ----
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    // ---- Acciones ----

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            try {
                val perfil = api.verPerfil()
                _estado.value = EstadoCarga.Listo(perfil)
                _form.value = PerfilForm(nombre = perfil.nombre, telefono = perfil.telefono)
                _tocados.value = emptySet()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _estado.value = EstadoCarga.Error(mensajeDeError(e, "No se pudo cargar tu perfil."))
            }
        }
    }

    fun actualizarNombre(valor: String) {
        _form.update { it.copy(nombre = valor.take(PerfilValidator.NOMBRE_MAX)) }
        _errorDatos.value = null
    }

    // Se permiten espacios y guion mientras se escribe ("9 1234 5678"); se limpian al guardar
    fun actualizarTelefono(valor: String) {
        _form.update { it.copy(telefono = valor.take(12)) }
        _errorDatos.value = null
    }

    fun tocar(campo: CampoPerfil) = _tocados.update { it + campo }

    fun guardarDatos() {
        if (_guardandoDatos.value) return
        _tocados.value = CampoPerfil.entries.toSet()

        val datos = _form.value
        if (PerfilValidator.validar(datos).hayErrores) return

        viewModelScope.launch {
            _guardandoDatos.value = true
            _errorDatos.value = null
            try {
                val perfil = api.actualizarPerfil(
                    nombre = PerfilValidator.limpiarNombre(datos.nombre),
                    telefono = PerfilValidator.limpiarTelefono(datos.telefono)
                )
                _estado.value = EstadoCarga.Listo(perfil)
                _form.value = PerfilForm(nombre = perfil.nombre, telefono = perfil.telefono)
                _tocados.value = emptySet()
                _mensaje.value = "Tus datos se guardaron correctamente."
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _errorDatos.value = mensajeDeError(e, "No se pudieron guardar tus datos.")
            } finally {
                _guardandoDatos.value = false
            }
        }
    }

    fun actualizarClaveActual(valor: String) {
        _claveForm.update { it.copy(actual = valor.take(PerfilValidator.CLAVE_MAX)) }
        _errorClave.value = null
    }

    fun actualizarClaveNueva(valor: String) {
        _claveForm.update { it.copy(nueva = valor.take(PerfilValidator.CLAVE_MAX)) }
        _errorClave.value = null
    }

    fun actualizarConfirmacion(valor: String) {
        _claveForm.update { it.copy(confirmacion = valor.take(PerfilValidator.CLAVE_MAX)) }
        _errorClave.value = null
    }

    fun tocar(campo: CampoClave) = _clavesTocadas.update { it + campo }

    fun cambiarClave() {
        if (_cambiandoClave.value) return
        _clavesTocadas.value = CampoClave.entries.toSet()

        val datos = _claveForm.value
        if (PerfilValidator.validar(datos).hayErrores) return

        viewModelScope.launch {
            _cambiandoClave.value = true
            _errorClave.value = null
            try {
                api.cambiarClave(claveActual = datos.actual, claveNueva = datos.nueva)
                _claveForm.value = ClaveForm()
                _clavesTocadas.value = emptySet()
                _mensaje.value = "Tu contraseña se cambió correctamente."
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                // Ej. 400 "La contraseña actual no es correcta"
                _errorClave.value = mensajeDeError(e, "No se pudo cambiar la contraseña.")
            } finally {
                _cambiandoClave.value = false
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}
