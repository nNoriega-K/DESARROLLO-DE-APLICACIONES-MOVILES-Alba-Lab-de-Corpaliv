package com.example.corpaliv.data.remote.dto

import com.google.gson.annotations.SerializedName

// DTOs: la forma exacta del JSON que viaja entre la app y el servidor.
// Gson (el conversor de Retrofit) los llena y los convierte a JSON solo.
// Todos los campos son opcionales (?) porque Gson deja null lo que no venga en la respuesta.

// ---------- auth-service ----------
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val status: String? = null,   // "ok" o "error"
    val token: String? = null,    // el JWT
    val role: String? = null      // "USER" o "ADMIN"
)

data class MensajeResponse(
    val message: String? = null   // "Usuario creado exitosamente!" o "Usuario ya existe!"
)

// Perfil del usuario (GET y PUT /auth/perfil). Nunca trae la contrasena.
data class PerfilDto(
    val email: String? = null,
    val nombre: String? = null,
    val telefono: String? = null,
    val role: String? = null
)

data class ActualizarPerfilRequest(
    val nombre: String,
    val telefono: String
)

data class CambiarClaveRequest(
    val claveActual: String,
    val claveNueva: String
)

// ---------- recuperacion-service ----------
data class SolicitarCodigoRequest(
    val email: String
)

data class RestablecerClaveRequest(
    val email: String,
    val codigo: String,
    val claveNueva: String
)

// ---------- producto-service ----------
data class ProductoDto(
    val id: Long? = null,
    val sku: String? = null,
    val nombre: String? = null,
    val precio: Int? = null,
    val descripcion: String? = null,
    val categoria: String? = null,
    val imagen: String? = null,
    val disponibles: Int? = null,
    val tipoOpcion: String? = null,
    val opciones: List<String>? = null
)

// ---------- donacion-service ----------
data class DonacionDto(
    val id: Long? = null,
    val nombre: String? = null,
    val correo: String? = null,
    val monto: Int? = null,
    val ubicacion: String? = null,
    val fechaCargo: Long? = null,
    val creadaEn: Long? = null,
    val estado: String? = null
)

// Errores de los microservicios: {"status":400,"message":"precio: El precio debe ser mayor que 0", ...}
data class ErrorResponse(
    val message: String? = null
)

// ---------- API externa (ExchangeRate-API) ----------
// {"result":"success","base_code":"CLP","time_last_update_unix":1763683351,"rates":{"USD":0.00106,...}}
data class TipoCambioResponse(
    val result: String? = null,
    @SerializedName("base_code") val monedaBase: String? = null,
    @SerializedName("time_last_update_unix") val actualizadoUnix: Long? = null,
    val rates: Map<String, Double>? = null
)
