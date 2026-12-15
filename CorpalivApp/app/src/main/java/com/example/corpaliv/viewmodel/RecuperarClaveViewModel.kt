package com.example.corpaliv.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.model.CampoRecuperar
import com.example.corpaliv.data.model.PasoRecuperacion
import com.example.corpaliv.data.model.RecuperarErrores
import com.example.corpaliv.data.model.RecuperarForm
import com.example.corpaliv.data.remote.Backend
import com.example.corpaliv.data.remote.RecuperacionApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

// "Olvide mi contrasena" contra recuperacion-service:
//   Paso 1: solicitarCodigo() -> POST /recuperacion/solicitar  (llega un codigo al correo)
//   Paso 2: restablecer()     -> POST /recuperacion/restablecer (codigo + contrasena nueva)
// Las reglas estan en RecuperarClaveValidator.
class RecuperarClaveViewModel(
    private val api: RecuperacionApi = Backend.recuperacion
) : ViewModel() {

    private val _paso = MutableStateFlow(PasoRecuperacion.Correo)
    val paso: StateFlow<PasoRecuperacion> = _paso.asStateFlow()

    private val _form = MutableStateFlow(RecuperarForm())
    val form: StateFlow<RecuperarForm> = _form.asStateFlow()

    private val _tocados = MutableStateFlow<Set<CampoRecuperar>>(emptySet())

    val errores: StateFlow<RecuperarErrores> = combine(_form, _paso, _tocados) { datos, paso, tocados ->
        RecuperarClaveValidator.validar(datos, paso).soloDe(tocados)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, RecuperarErrores())

    private val _procesando = MutableStateFlow(false)
    val procesando: StateFlow<Boolean> = _procesando.asStateFlow()

    // Error del servidor (codigo incorrecto, sin conexion...)
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Mensaje del servidor para mostrar arriba del paso ("Te enviamos un codigo...", "Tu contrasena se cambio")
    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    // ---- Escritura ----

    fun actualizarCorreo(valor: String) = editar { it.copy(correo = valor.take(80)) }

    // Solo numeros, maximo 6
    fun actualizarCodigo(valor: String) =
        editar { it.copy(codigo = valor.filter(Char::isDigit).take(RecuperarClaveValidator.LARGO_CODIGO)) }

    fun actualizarNueva(valor: String) = editar { it.copy(nueva = valor.take(RecuperarClaveValidator.CLAVE_MAX)) }

    fun actualizarConfirmacion(valor: String) =
        editar { it.copy(confirmacion = valor.take(RecuperarClaveValidator.CLAVE_MAX)) }

    fun tocar(campo: CampoRecuperar) = _tocados.update { it + campo }

    private fun editar(cambio: (RecuperarForm) -> RecuperarForm) {
        _form.update(cambio)
        _error.value = null
    }

    // ---- Paso 1 ----

    fun solicitarCodigo() {
        if (_procesando.value) return
        _tocados.update { it + CampoRecuperar.Correo }
        val datos = _form.value
        if (RecuperarClaveValidator.validar(datos, PasoRecuperacion.Correo).hayErrores) return

        ejecutar {
            _aviso.value = api.solicitarCodigo(datos.correo)
            _paso.value = PasoRecuperacion.Codigo
            _tocados.value = emptySet()
        }
    }

    // ---- Paso 2 ----

    fun restablecer() {
        if (_procesando.value) return
        _tocados.value = CampoRecuperar.entries.toSet()
        val datos = _form.value
        if (RecuperarClaveValidator.validar(datos, PasoRecuperacion.Codigo).hayErrores) return

        ejecutar {
            _aviso.value = api.restablecer(datos.correo, datos.codigo, datos.nueva)
            _paso.value = PasoRecuperacion.Listo
            // Se borran el codigo y las contrasenas; el correo queda para iniciar sesion
            _form.value = RecuperarForm(correo = datos.correo.trim())
            _tocados.value = emptySet()
        }
    }

    // Al abrir la pantalla: trae el correo que el usuario ya habia escrito en el login
    fun usarCorreo(correo: String) {
        if (_paso.value == PasoRecuperacion.Correo && _form.value.correo.isBlank()) {
            _form.update { it.copy(correo = correo.trim()) }
        }
    }

    // Al salir de la pantalla: queda lista para la proxima vez
    fun reiniciar() {
        _paso.value = PasoRecuperacion.Correo
        _form.value = RecuperarForm()
        _tocados.value = emptySet()
        _error.value = null
        _aviso.value = null
    }

    // "No me llego el codigo" / "Cambiar correo": vuelve al paso 1
    fun volverAlCorreo() {
        _paso.value = PasoRecuperacion.Correo
        _form.update { RecuperarForm(correo = it.correo) }
        _tocados.value = emptySet()
        _error.value = null
        _aviso.value = null
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        viewModelScope.launch {
            _procesando.value = true
            _error.value = null
            try {
                accion()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _error.value = mensajeDeError(e)
            } finally {
                _procesando.value = false
            }
        }
    }
}
