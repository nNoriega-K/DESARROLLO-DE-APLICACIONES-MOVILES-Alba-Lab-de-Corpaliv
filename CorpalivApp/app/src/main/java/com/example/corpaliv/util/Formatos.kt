package com.example.corpaliv.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val LOCALE_CL = Locale("es", "CL")

// 5000 -> "$5.000"
fun formatoPesos(monto: Int): String = "\$" + NumberFormat.getInstance(LOCALE_CL).format(monto)

// El DatePicker entrega la fecha a medianoche UTC, por eso se formatea tambien en UTC.
// Si se usara la zona horaria del telefono, en Chile se vería un dia antes.
fun formatoFechaUtc(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", LOCALE_CL).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))

// Hoy a medianoche UTC, para comparar con la fecha que entrega el DatePicker
fun hoyUtcMillis(): Long {
    val local = Calendar.getInstance()
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH)
        )
    }.timeInMillis
}

// 1760000000000 -> "09/10/2025 08:53" (en la zona horaria del telefono)
fun formatoFechaHora(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", LOCALE_CL).format(Date(millis))


// 1 -> "1 unidad", 3 -> "3 unidades"
fun textoUnidades(cantidad: Int): String =
    if (cantidad == 1) "1 unidad" else "$cantidad unidades"
