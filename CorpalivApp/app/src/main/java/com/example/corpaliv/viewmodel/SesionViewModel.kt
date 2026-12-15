package com.example.corpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.local.Sesion
import com.example.corpaliv.data.remote.AuthApi
import com.example.corpaliv.data.remote.Backend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

data class SesionForm(
    val correo: String = "",
    val clave: String = "",
    val creandoCuenta: Boolean = false  // false = iniciar sesion, true = crear cuenta
)

// Login y registro contra auth-service. Si todo sale bien, guarda el JWT en Sesion
// y las pantallas que lo necesitan se muestran solas.
class SesionViewModel(
    private val api: AuthApi = Backend.auth
) : ViewModel() {

    private val _form = MutableStateFlow(SesionForm())
    val form: StateFlow<SesionForm> = _form.asStateFlow()

    private val _procesando = MutableStateFlow(false)
    val procesando: StateFlow<Boolean> = _procesando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun actualizarCorreo(valor: String) {
        _form.update { it.copy(correo = valor.take(80)) }
        _error.value = null
    }

    fun actualizarClave(valor: String) {
        _form.update { it.copy(clave = valor.take(64)) }
        _error.value = null
    }

    fun cambiarModo() {
        _form.update { it.copy(creandoCuenta = !it.creandoCuenta) }
        _error.value = null
    }

    fun enviar() {
        if (_procesando.value) return
        val datos = _form.value
        val correo = datos.correo.trim()

        _error.value = when {
            !CORREO.matches(correo) -> "Ingresa un correo válido, por ejemplo nombre@correo.cl"
            datos.clave.length < CLAVE_MINIMA -> "La contraseña debe tener al menos $CLAVE_MINIMA caracteres"
            else -> null
        }
        if (_error.value != null) return

        viewModelScope.launch {
            _procesando.value = true
            try {
                val ingreso = withContext(Dispatchers.IO) {
                    // Al crear la cuenta se inicia sesion de inmediato
                    if (datos.creandoCuenta) api.registrar(correo, datos.clave)
                    api.login(correo, datos.clave)
                }
                Sesion.guardar(ingreso.token, correo, ingreso.rol)
                _form.value = SesionForm()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _error.value = mensajeDeError(e)
            } finally {
                _procesando.value = false
            }
        }
    }

    // Al volver de "Olvide mi contrasena": deja el correo escrito y la clave vacia, en modo ingresar
    fun usarCorreoRecuperado(correo: String) {
        _form.value = SesionForm(correo = correo.trim())
        _error.value = null
    }

    fun cerrarSesion() = Sesion.cerrar()

    companion object {
        const val CLAVE_MINIMA = 4
        private val CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
