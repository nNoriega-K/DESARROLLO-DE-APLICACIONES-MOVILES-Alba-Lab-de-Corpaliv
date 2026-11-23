package com.example.miapp.data.remote

import org.json.JSONObject

// Lo que entrega el login: el JWT y el rol del usuario ("USER" o "ADMIN")
data class Ingreso(val token: String, val rol: String) {
    val esAdmin: Boolean get() = rol == ROL_ADMIN
}

const val ROL_ADMIN = "ADMIN"

// auth-service (a traves del gateway): POST /auth/login y POST /auth/register.
// Son las unicas rutas que no piden token.
class AuthApi(private val cliente: ApiClient) {

    // Devuelve el JWT y el rol. El servidor responde 200 con {"status":"error"} si los datos no calzan.
    fun login(email: String, password: String): Ingreso {
        val respuesta = JSONObject(cliente.post("/auth/login", credenciales(email, password)))
        val token = respuesta.textoONull("token")
        if (respuesta.textoONull("status") != "ok" || token.isNullOrBlank()) {
            throw ApiException(401, "Correo o contraseña incorrectos.")
        }
        return Ingreso(token = token, rol = respuesta.textoONull("role") ?: "USER")
    }

    // Crea la cuenta. El servidor responde 200 tambien cuando el correo ya existe,
    // por eso se revisa el texto del mensaje.
    fun registrar(email: String, password: String) {
        val respuesta = JSONObject(cliente.post("/auth/register", credenciales(email, password)))
        val mensaje = respuesta.textoONull("message").orEmpty()
        if (mensaje.contains("ya existe", ignoreCase = true)) {
            throw ApiException(409, "Ya existe una cuenta con ese correo. Inicia sesión.")
        }
    }

    private fun credenciales(email: String, password: String) = JSONObject()
        .put("email", email.trim())
        .put("password", password)
}
