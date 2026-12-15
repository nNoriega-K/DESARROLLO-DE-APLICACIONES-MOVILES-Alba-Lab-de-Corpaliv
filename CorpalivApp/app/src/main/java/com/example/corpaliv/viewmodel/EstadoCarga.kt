package com.example.corpaliv.viewmodel

import com.example.corpaliv.data.remote.ApiException
import com.example.corpaliv.data.remote.SinConexionException

// Estado de una pantalla que trae datos del backend
sealed interface EstadoCarga<out T> {
    data object Cargando : EstadoCarga<Nothing>
    data class Listo<T>(val datos: T) : EstadoCarga<T>
    data class Error(val mensaje: String) : EstadoCarga<Nothing>
}

// Mensaje para mostrar al usuario segun lo que fallo
fun mensajeDeError(e: Throwable, porDefecto: String = "Ocurrió un error. Inténtalo de nuevo."): String =
    when (e) {
        is ApiException, is SinConexionException -> e.message ?: porDefecto
        else -> porDefecto
    }
