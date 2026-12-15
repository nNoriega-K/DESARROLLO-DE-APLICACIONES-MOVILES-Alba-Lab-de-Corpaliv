package com.example.corpaliv.data.remote

import com.example.corpaliv.data.remote.dto.ErrorResponse
import com.google.gson.Gson
import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException

// El servidor respondio con un error (400, 403, 404, 500...). "mensaje" ya viene listo para mostrar.
open class ApiException(val codigo: Int, mensaje: String) : Exception(mensaje)

// 401: el token no existe, es invalido o ya vencio (dura 1 hora). Hay que iniciar sesion otra vez.
class SesionExpiradaException :
    ApiException(401, "Tu sesión expiró. Inicia sesión de nuevo.")

// No hubo respuesta: el backend esta apagado, la URL esta mal o no hay internet.
class SinConexionException(causa: Throwable) :
    IOException("No se pudo conectar con el servidor. Revisa que el backend esté encendido.", causa)

// Ejecuta una llamada de Retrofit y convierte sus errores en las excepciones de la app,
// para que los ViewModels muestren un mensaje claro.
suspend fun <T> llamarApi(llamada: suspend () -> T): T =
    try {
        llamada()
    } catch (e: HttpException) {
        val codigo = e.code()
        if (codigo == 401) throw SesionExpiradaException()
        throw ApiException(codigo, mensajeDeError(codigo, e.response()?.errorBody()?.string()))
    } catch (e: JsonParseException) {
        throw ApiException(502, "El servidor respondió con datos que no se pueden leer.")
    } catch (e: IOException) {
        throw SinConexionException(e)
    }

// Los microservicios devuelven {"message": "..."} en los errores (donacion-service y producto-service
// lo traen con el detalle de cada campo). Si no viene, se usa un mensaje generico.
fun mensajeDeError(codigo: Int, cuerpo: String?): String {
    val delServidor = try {
        Gson().fromJson(cuerpo, ErrorResponse::class.java)?.message
    } catch (e: Exception) {
        null
    }
    if (!delServidor.isNullOrBlank()) return delServidor
    return when (codigo) {
        403 -> "No tienes permiso para hacer esto."
        404 -> "No se encontró lo que buscabas."
        429 -> "Demasiadas consultas. Intenta en unos minutos."
        in 500..599 -> "El servidor tuvo un problema ($codigo). Inténtalo más tarde."
        else -> "Error del servidor ($codigo)."
    }
}
