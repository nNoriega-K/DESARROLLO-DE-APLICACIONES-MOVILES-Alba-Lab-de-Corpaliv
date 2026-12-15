package com.example.corpaliv.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.local.AppDatabase
import com.example.corpaliv.data.model.CampoNota
import com.example.corpaliv.data.model.Nota
import com.example.corpaliv.data.model.NotaErrores
import com.example.corpaliv.data.model.NotaForm
import com.example.corpaliv.data.repository.NotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class NotasViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio =
        NotaRepository(AppDatabase.getInstance(application).notaDao())

    // ---- Formulario ----
    private val _form = MutableStateFlow(NotaForm())
    val form: StateFlow<NotaForm> = _form.asStateFlow()

    // Campos que el usuario ya toco: solo a esos se les muestra el error
    private val _tocados = MutableStateFlow<Set<CampoNota>>(emptySet())

    // Los errores se recalculan solos cada vez que cambia el formulario,
    // asi desaparecen apenas el usuario corrige el campo.
    val errores: StateFlow<NotaErrores> = combine(_form, _tocados) { datos, tocados ->
        NotaValidator.validar(datos).soloDe(tocados)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotaErrores())

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    // ---- Lista y busqueda ----
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    // Cantidad total de notas guardadas (sin filtrar)
    val totalNotas: StateFlow<Int> = repositorio.notas
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    // Notas que coinciden con lo que se escribe en el buscador (en titulo o contenido)
    val notas: StateFlow<List<Nota>> = combine(repositorio.notas, _busqueda) { lista, texto ->
        val consulta = texto.trim()
        if (consulta.isEmpty()) {
            lista
        } else {
            lista.filter {
                it.titulo.contains(consulta, ignoreCase = true) ||
                        it.contenido.contains(consulta, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ---- Mensajes para el usuario (se muestran en un Snackbar) ----
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    // ---- Acciones ----

    fun actualizarTitulo(valor: String) =
        _form.update { it.copy(titulo = valor.take(NotaValidator.TITULO_MAX)) }

    fun actualizarContenido(valor: String) =
        _form.update { it.copy(contenido = valor.take(NotaValidator.CONTENIDO_MAX)) }

    // Se llama cuando el usuario sale de un campo
    fun tocar(campo: CampoNota) = _tocados.update { it + campo }

    fun actualizarBusqueda(valor: String) {
        _busqueda.value = valor.take(50)
    }

    fun guardar() {
        if (_guardando.value) return

        // Al presionar "Guardar" se muestran los errores de TODOS los campos
        _tocados.value = CampoNota.entries.toSet()

        val datos = _form.value
        if (NotaValidator.validar(datos).hayErrores) return

        viewModelScope.launch {
            _guardando.value = true
            try {
                repositorio.guardar(datos)
                _form.value = NotaForm()
                _tocados.value = emptySet()
                _mensaje.value = "Nota guardada correctamente."
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _mensaje.value = "No se pudo guardar la nota. Inténtalo de nuevo."
            } finally {
                _guardando.value = false
            }
        }
    }

    fun eliminar(nota: Nota) {
        viewModelScope.launch {
            try {
                repositorio.eliminar(nota)
                _mensaje.value = "Nota eliminada."
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _mensaje.value = "No se pudo eliminar la nota."
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}
