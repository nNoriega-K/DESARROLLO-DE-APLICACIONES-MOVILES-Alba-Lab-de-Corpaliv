package com.example.miapp.data.remote

import com.example.miapp.data.remote.dto.LoginRequest

// Lo que entrega el login: el JWT y el rol del usuario ("USER" o "ADMIN")
data class Ingreso(val token: String, val rol: String) {
    val esAdmin: Boolean get() = rol == ROL_ADMIN
}

const val ROL_ADMIN = "ADMIN"

// auth-service (a traves del gateway) usando Retrofit (AuthService).
// Son las unicas rutas que no piden token.
class AuthApi(private val servicio: AuthService = RetrofitService.auth) {

    // Devuelve el JWT y el rol. El servidor responde 200 con {"status":"error"} si los datos no calzan.
    suspend fun login(email: String, password: String): Ingreso {
        val respuesta = llamarApi { servicio.login(LoginRequest(email.trim(), password)) }
        val token = respuesta.token
        if (respuesta.status != "ok" || token.isNullOrBlank()) {
            throw ApiException(401, "Correo o contraseña incorrectos.")
        }
        return Ingreso(token = token, rol = respuesta.role ?: "USER")
    }

    // Crea la cuenta. El servidor responde 200 tambien cuando el correo ya existe,
    // por eso se revisa el texto del mensaje.
    suspend fun registrar(email: String, password: String) {
        val respuesta = llamarApi { servicio.registrar(LoginRequest(email.trim(), password)) }
        if (respuesta.message.orEmpty().contains("ya existe", ignoreCase = true)) {
            throw ApiException(409, "Ya existe una cuenta con ese correo. Inicia sesión.")
        }
    }
}
