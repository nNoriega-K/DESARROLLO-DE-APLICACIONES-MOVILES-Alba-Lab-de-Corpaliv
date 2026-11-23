package com.example.miapp.data.remote

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// Direccion del backend (api-gateway de los microservicios).
// - Emulador Android: 10.0.2.2 es "localhost" del PC donde corre Docker.
// - Telefono real: cambiar por la IP del PC en la red (ej. "http://192.168.1.20:9090").
object ApiConfig {
    const val URL_BASE = "http://10.0.2.2:9090"
    const val TIMEOUT_MS = 10_000
}

// El servidor respondio con un error (400, 404, 500...). "mensaje" ya viene listo para mostrar.
open class ApiException(val codigo: Int, mensaje: String) : Exception(mensaje)

// 401: el token no existe, es invalido o ya vencio (dura 1 hora). Hay que iniciar sesion otra vez.
class SesionExpiradaException :
    ApiException(401, "Tu sesión expiró. Inicia sesión de nuevo.")

// No hubo respuesta: el backend esta apagado, la URL esta mal o no hay internet.
class SinConexionException(causa: Throwable) :
    IOException("No se pudo conectar con el servidor. Revisa que el backend esté encendido.", causa)

// Cliente HTTP minimo (sin librerias extra: HttpURLConnection y org.json vienen con Android).
// Las llamadas BLOQUEAN el hilo: los repositorios las ejecutan en Dispatchers.IO.
// - token: entrega el JWT actual (o null) para mandarlo en "Authorization: Bearer ..."
// - alExpirar: se llama cuando el servidor responde 401 (la app vuelve al login)
class ApiClient(
    private val urlBase: String,
    private val token: () -> String? = { null },
    private val alExpirar: () -> Unit = {}
) {

    fun get(ruta: String): String = enviar("GET", ruta, null)

    fun post(ruta: String, cuerpo: JSONObject): String = enviar("POST", ruta, cuerpo.toString())

    fun put(ruta: String, cuerpo: JSONObject): String = enviar("PUT", ruta, cuerpo.toString())

    fun delete(ruta: String) {
        enviar("DELETE", ruta, null)
    }

    private fun enviar(metodo: String, ruta: String, cuerpo: String?): String {
        val conexion = try {
            URL(urlBase.trimEnd('/') + ruta).openConnection() as HttpURLConnection
        } catch (e: IOException) {
            throw SinConexionException(e)
        }

        try {
            conexion.requestMethod = metodo
            conexion.connectTimeout = ApiConfig.TIMEOUT_MS
            conexion.readTimeout = ApiConfig.TIMEOUT_MS
            conexion.setRequestProperty("Accept", "application/json")
            token()?.takeIf { it.isNotBlank() }?.let {
                conexion.setRequestProperty("Authorization", "Bearer $it")
            }

            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conexion.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
            }

            val codigo = conexion.responseCode
            val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val texto = flujo?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""

            when {
                codigo in 200..299 -> return texto
                codigo == 401 -> {
                    alExpirar()
                    throw SesionExpiradaException()
                }
                else -> throw ApiException(codigo, mensajeDeError(codigo, texto))
            }
        } catch (e: IOException) {
            throw SinConexionException(e)
        } finally {
            conexion.disconnect()
        }
    }

    // Los microservicios devuelven {"message": "..."} en los errores (donacion-service
    // lo trae con el detalle de cada campo). Si no viene, se usa un mensaje generico.
    private fun mensajeDeError(codigo: Int, texto: String): String {
        val delServidor = try {
            JSONObject(texto).let { if (it.isNull("message")) "" else it.getString("message") }
        } catch (e: Exception) {
            ""
        }
        if (delServidor.isNotBlank()) return delServidor
        return when (codigo) {
            403 -> "No tienes permiso para hacer esto."
            404 -> "No se encontró lo que buscabas."
            in 500..599 -> "El servidor tuvo un problema ($codigo). Inténtalo más tarde."
            else -> "Error del servidor ($codigo)."
        }
    }
}

// org.json en Android devuelve el texto "null" con optString cuando el valor es null.
// Estas funciones devuelven null de verdad.
internal fun JSONObject.textoONull(campo: String): String? =
    if (!has(campo) || isNull(campo)) null else getString(campo)

internal fun JSONObject.enteroONull(campo: String): Int? =
    if (!has(campo) || isNull(campo)) null else getInt(campo)

internal fun JSONObject.largoONull(campo: String): Long? =
    if (!has(campo) || isNull(campo)) null else getLong(campo)
