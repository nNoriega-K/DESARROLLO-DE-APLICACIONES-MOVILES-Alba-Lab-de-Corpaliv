package com.example.corpaliv.util

import java.text.NumberFormat
import java.util.Locale

// Conversion de pesos chilenos a otra moneda con la tasa de la API externa (1 CLP = tasa)
object Conversor {

    // 5000 CLP con tasa 0.00106 -> 5.3
    fun convertir(montoClp: Int, tasa: Double): Double = montoClp * tasa

    // 5.3 -> "US$5,30"
    fun dolares(valor: Double): String = "US$" + dosDecimales(valor)

    // 4.6 -> "€4,60"
    fun euros(valor: Double): String = "€" + dosDecimales(valor)

    // Formato chileno: miles con punto y decimales con coma (1234.5 -> "1.234,50")
    private fun dosDecimales(valor: Double): String =
        NumberFormat.getNumberInstance(Locale("es", "CL")).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(valor)
}
