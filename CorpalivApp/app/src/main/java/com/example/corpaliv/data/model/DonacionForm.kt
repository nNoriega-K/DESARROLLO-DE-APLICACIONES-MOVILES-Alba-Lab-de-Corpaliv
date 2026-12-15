package com.example.corpaliv.data.model

// Datos que el usuario va escribiendo en el formulario de donaciones.
// Los campos numericos se guardan como texto con SOLO digitos (la pantalla les da formato).
data class DonacionForm(
    val nombre: String = "",
    val correo: String = "",
    val ubicacion: String = "",        // ciudad o comuna de Chile desde donde dona
    val monto: String = "",
    val fechaCargo: Long? = null,      // milisegundos en UTC (asi los entrega el DatePicker)
    val numeroTarjeta: String = "",
    val vencimiento: String = "",      // "MMAA", por ejemplo "0828"
    val cvv: String = "",
    val aceptaTerminos: Boolean = false
)

// Resumen que se muestra al terminar. Nunca incluye datos de la tarjeta.
data class DonacionConfirmada(
    val nombre: String,
    val monto: Int,
    val ubicacion: String
)
