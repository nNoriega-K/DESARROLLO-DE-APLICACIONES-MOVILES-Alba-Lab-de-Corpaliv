package com.example.corpaliv.data.model

// Donacion tal como la guarda y devuelve donacion-service (ya no se guarda en Room).
// A proposito NO tiene numero de tarjeta ni CVV: esos datos nunca salen del telefono.
data class Donacion(
    val id: Long = 0,
    val nombre: String,
    val correo: String,
    val monto: Int,
    val ubicacion: String,  // ciudad o comuna de Chile desde donde se dono
    val fechaCargo: Long,   // milisegundos UTC
    val creadaEn: Long,     // cuando la registro el servidor
    val estado: String = "RECIBIDA"
)
