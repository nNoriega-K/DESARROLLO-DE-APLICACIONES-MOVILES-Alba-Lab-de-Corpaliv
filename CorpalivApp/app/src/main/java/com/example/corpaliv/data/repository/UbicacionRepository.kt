package com.example.corpaliv.data.repository

import com.example.corpaliv.data.local.ComunasChile
import com.example.corpaliv.data.model.Ubicacion
import java.text.Normalizer

// Busca ciudades y comunas de Chile. Ignora mayusculas, tildes y espacios de mas:
// "nunoa", "ÑUÑOA" y "Ñuñoa" encuentran lo mismo.
object UbicacionRepository {

    const val LIMITE_SUGERENCIAS = 6

    // Cada comuna junto a su nombre "normalizado", calculado una sola vez
    private val indice: List<Pair<Ubicacion, String>> =
        ComunasChile.todas.map { it to normalizar(it.comuna) }

    // Sugerencias para lo que el usuario va escribiendo:
    // primero las que EMPIEZAN con el texto, despues las que lo CONTIENEN.
    fun buscar(texto: String, limite: Int = LIMITE_SUGERENCIAS): List<Ubicacion> {
        val consulta = normalizar(texto)
        if (consulta.isEmpty()) return emptyList()

        val empiezan = indice.filter { it.second.startsWith(consulta) }
        val contienen = indice.filter {
            !it.second.startsWith(consulta) && it.second.contains(consulta)
        }
        return (empiezan + contienen).map { it.first }.take(limite)
    }

    // La comuna cuyo nombre es exactamente el texto (sin importar mayusculas ni tildes), o null
    fun encontrarExacta(texto: String): Ubicacion? {
        val consulta = normalizar(texto)
        if (consulta.isEmpty()) return null
        return indice.firstOrNull { it.second == consulta }?.first
    }

    private fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
            .trim()
            .replace(Regex("\\s+"), " ")
}
