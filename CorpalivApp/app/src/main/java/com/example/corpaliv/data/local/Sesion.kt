package com.example.corpaliv.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Sesion del usuario: el JWT que entrega auth-service y el correo con que entro.
// Se guarda en SharedPreferences para no pedir login cada vez que se abre la app
// (el token dura 1 hora; cuando vence, el servidor responde 401 y se cierra la sesion).
// MainActivity llama a iniciar() antes de dibujar la app.
object Sesion {

    private const val ARCHIVO = "sesion"
    private const val CLAVE_TOKEN = "token"
    private const val CLAVE_CORREO = "correo"
    private const val CLAVE_ROL = "rol"

    private var preferencias: SharedPreferences? = null

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    private val _correo = MutableStateFlow<String?>(null)
    val correo: StateFlow<String?> = _correo.asStateFlow()

    // "USER" o "ADMIN" (el ADMIN ve la pantalla para administrar productos)
    private val _rol = MutableStateFlow<String?>(null)
    val rol: StateFlow<String?> = _rol.asStateFlow()

    fun iniciar(context: Context) {
        if (preferencias != null) return
        val prefs = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        preferencias = prefs
        _token.value = prefs.getString(CLAVE_TOKEN, null)
        _correo.value = prefs.getString(CLAVE_CORREO, null)
        _rol.value = prefs.getString(CLAVE_ROL, null)
    }

    fun guardar(token: String, correo: String, rol: String) {
        preferencias?.edit()
            ?.putString(CLAVE_TOKEN, token)
            ?.putString(CLAVE_CORREO, correo)
            ?.putString(CLAVE_ROL, rol)
            ?.apply()
        _token.value = token
        _correo.value = correo
        _rol.value = rol
    }

    fun cerrar() {
        preferencias?.edit()?.clear()?.apply()
        _token.value = null
        _correo.value = null
        _rol.value = null
    }
}
