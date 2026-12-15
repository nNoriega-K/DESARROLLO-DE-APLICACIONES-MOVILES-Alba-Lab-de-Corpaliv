package com.example.corpaliv.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.model.ProductoErrores
import com.example.corpaliv.data.model.ProductoForm
import com.example.corpaliv.data.remote.ProductoRemoto
import com.example.corpaliv.data.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

// Formulario abierto: id = null cuando se crea un producto nuevo
data class EdicionProducto(
    val id: Long? = null,
    val form: ProductoForm = ProductoForm(),
    val errores: ProductoErrores = ProductoErrores(),
    val mostrarErrores: Boolean = false,  // los errores aparecen despues del primer "Guardar"
    val guardando: Boolean = false
) {
    val esNuevo: Boolean get() = id == null
}

// Pantalla "Administrar productos" (solo ADMIN): lista, crea, edita y borra en producto-service
class AdminProductosViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = ProductoRepository(application)

    private val _estado = MutableStateFlow<EstadoCarga<List<ProductoRemoto>>>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga<List<ProductoRemoto>>> = _estado.asStateFlow()

    private val _edicion = MutableStateFlow<EdicionProducto?>(null)
    val edicion: StateFlow<EdicionProducto?> = _edicion.asStateFlow()

    // Aviso corto para el usuario ("Producto guardado", o el error del servidor)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            _estado.value = try {
                EstadoCarga.Listo(repositorio.listarParaAdministrar())
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                EstadoCarga.Error(mensajeDeError(e, "No se pudo cargar el catálogo."))
            }
        }
    }

    // ---- Formulario ----

    fun nuevo() {
        _edicion.value = EdicionProducto()
    }

    fun editar(producto: ProductoRemoto) {
        _edicion.value = EdicionProducto(id = producto.id, form = ProductoValidator.aFormulario(producto))
    }

    fun cerrarFormulario() {
        if (_edicion.value?.guardando == true) return
        _edicion.value = null
    }

    // Cada campo del formulario llama a esto con el cambio que corresponde
    fun cambiar(cambio: (ProductoForm) -> ProductoForm) {
        _edicion.update { actual ->
            actual?.let {
                val form = cambio(it.form)
                it.copy(form = form, errores = ProductoValidator.validar(form))
            }
        }
    }

    fun guardar() {
        val actual = _edicion.value ?: return
        if (actual.guardando) return

        val errores = ProductoValidator.validar(actual.form)
        if (errores.hayErrores) {
            _edicion.value = actual.copy(errores = errores, mostrarErrores = true)
            return
        }

        viewModelScope.launch {
            _edicion.value = actual.copy(guardando = true)
            try {
                val producto = ProductoValidator.aRemoto(actual.form, actual.id ?: 0)
                if (actual.esNuevo) repositorio.crear(producto) else repositorio.actualizar(producto)
                _edicion.value = null
                _mensaje.value = if (actual.esNuevo) "Producto creado" else "Producto actualizado"
                cargar()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _edicion.update { it?.copy(guardando = false) }
                _mensaje.value = mensajeDeError(e, "No se pudo guardar el producto.")
            }
        }
    }

    fun eliminar(producto: ProductoRemoto) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(producto.id)
                _mensaje.value = "Se eliminó \"${producto.nombre}\""
                cargar()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _mensaje.value = mensajeDeError(e, "No se pudo eliminar el producto.")
            }
        }
    }

    fun imagenDe(producto: ProductoRemoto): Int = repositorio.imagenDe(producto)

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
