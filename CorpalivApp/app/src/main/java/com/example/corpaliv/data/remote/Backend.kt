package com.example.corpaliv.data.remote

// Acceso a los microservicios propios. Todas las llamadas usan Retrofit (RetrofitService):
// pasan por el api-gateway, llevan el token de la sesion y, si el servidor responde 401,
// la sesion se cierra (las pantallas que piden login vuelven a mostrar el formulario de ingreso).
object Backend {
    val auth = AuthApi()
    val productos = ProductoApi()
    val donaciones = DonacionApi()
    val recuperacion = RecuperacionApi()
}
