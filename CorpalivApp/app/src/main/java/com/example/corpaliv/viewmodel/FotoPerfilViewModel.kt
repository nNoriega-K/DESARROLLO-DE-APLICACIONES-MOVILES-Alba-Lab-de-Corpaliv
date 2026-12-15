package com.example.corpaliv.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.repository.FotoPerfilRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FotoPerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = FotoPerfilRepository(application)

    private val _foto = MutableStateFlow<ImageBitmap?>(null)
    val foto: StateFlow<ImageBitmap?> = _foto.asStateFlow()

    init {
        // Al abrir la app, carga la foto guardada (si existe)
        viewModelScope.launch {
            _foto.value = withContext(Dispatchers.IO) { repositorio.cargar() }
        }
    }

    // Direccion temporal donde la camara va a dejar la foto
    fun crearUriCamara(): Uri = repositorio.crearUriCamara()

    // La camara tomo la foto: se guarda como foto de perfil y se borra el temporal
    fun guardarFotoDeCamara(uri: Uri) {
        viewModelScope.launch {
            val nueva = withContext(Dispatchers.IO) {
                val resultado = repositorio.guardar(uri)
                repositorio.limpiarTemporales()
                resultado
            }
            if (nueva != null) _foto.value = nueva
        }
    }

    // El usuario cancelo la camara: se borra el archivo temporal que quedo vacio
    fun descartarFotosTemporales() {
        viewModelScope.launch(Dispatchers.IO) { repositorio.limpiarTemporales() }
    }

    fun guardarFoto(uri: Uri) {
        viewModelScope.launch {
            val nueva = withContext(Dispatchers.IO) { repositorio.guardar(uri) }
            if (nueva != null) _foto.value = nueva
        }
    }
}
