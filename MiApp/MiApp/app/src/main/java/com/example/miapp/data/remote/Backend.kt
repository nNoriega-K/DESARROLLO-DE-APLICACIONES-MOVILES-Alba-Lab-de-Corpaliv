package com.example.miapp.data.remote

import com.example.miapp.data.local.Sesion

// Unico punto de acceso a los microservicios. Todas las llamadas pasan por el api-gateway,
// llevan el token de la sesion y, si el servidor responde 401, la sesion se cierra
// (las pantallas que piden login vuelven a mostrar el formulario de ingreso).
object Backend {
    private val cliente = ApiClient(
        urlBase = ApiConfig.URL_BASE,
        token = { Sesion.token.value },
        alExpirar = { Sesion.cerrar() }
    )

    val auth = AuthApi(cliente)
    val productos = ProductoApi(cliente)
    val donaciones = DonacionApi(cliente)
}
