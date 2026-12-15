package com.example.corpaliv.data.remote

import com.example.corpaliv.data.remote.dto.ActualizarPerfilRequest
import com.example.corpaliv.data.remote.dto.CambiarClaveRequest
import com.example.corpaliv.data.remote.dto.LoginRequest
import com.example.corpaliv.data.remote.dto.PerfilDto

// Perfil del usuario con sesion (pantalla "Mi perfil"). El correo no se puede cambiar.
data class Perfil(
    val correo: String,
    val nombre: String,
    val telefono: String,
    val rol: String
)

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

    // GET /auth/perfil -> datos del usuario del token
    suspend fun verPerfil(): Perfil = llamarApi { servicio.verPerfil() }.aPerfil()

    // PUT /auth/perfil -> 200 con el perfil guardado (400 si el nombre o el telefono no son validos)
    suspend fun actualizarPerfil(nombre: String, telefono: String): Perfil =
        llamarApi { servicio.actualizarPerfil(ActualizarPerfilRequest(nombre, telefono)) }.aPerfil()

    // PUT /auth/perfil/clave -> 200; 400 si la contrasena actual no es correcta
    suspend fun cambiarClave(claveActual: String, claveNueva: String) {
        llamarApi { servicio.cambiarClave(CambiarClaveRequest(claveActual, claveNueva)) }
    }
}

// JSON del servidor -> modelo de la app (null pasa a texto vacio)
fun PerfilDto.aPerfil() = Perfil(
    correo = email.orEmpty(),
    nombre = nombre.orEmpty(),
    telefono = telefono.orEmpty(),
    rol = role ?: "USER"
)
