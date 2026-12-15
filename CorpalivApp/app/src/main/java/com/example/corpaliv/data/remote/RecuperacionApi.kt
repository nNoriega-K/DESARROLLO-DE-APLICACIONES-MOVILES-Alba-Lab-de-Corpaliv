package com.example.corpaliv.data.remote

import com.example.corpaliv.data.remote.dto.RestablecerClaveRequest
import com.example.corpaliv.data.remote.dto.SolicitarCodigoRequest

// recuperacion-service (a traves del gateway, SIN token) usando Retrofit (RecuperacionService).
// Paso 1: pedir el codigo que llega al correo. Paso 2: escribir el codigo y la contrasena nueva.
// Cada funcion devuelve el mensaje del servidor, listo para mostrar.
class RecuperacionApi(private val servicio: RecuperacionService = RetrofitService.recuperacion) {

    // POST /recuperacion/solicitar -> 200 siempre (aunque el correo no exista)
    suspend fun solicitarCodigo(correo: String): String =
        llamarApi { servicio.solicitar(SolicitarCodigoRequest(correo.trim())) }.message
            ?: "Si el correo está registrado, te enviamos un código."

    // POST /recuperacion/restablecer -> 200; 400 si el codigo esta mal, vencio o se bloqueo
    suspend fun restablecer(correo: String, codigo: String, claveNueva: String): String =
        llamarApi {
            servicio.restablecer(RestablecerClaveRequest(correo.trim(), codigo.trim(), claveNueva))
        }.message ?: "Tu contraseña se cambió. Ya puedes iniciar sesión."
}
