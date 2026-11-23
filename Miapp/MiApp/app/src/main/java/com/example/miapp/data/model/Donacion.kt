package com.example.miapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Donacion tal como se guarda en la base de datos local (tabla "donaciones").
// A proposito NO tiene numero de tarjeta ni CVV: esos datos nunca se guardan.
@Entity(tableName = "donaciones")
data class Donacion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val correo: String,
    val monto: Int,
    val ubicacion: String,  // ciudad o comuna de Chile desde donde se dono
    val fechaCargo: Long,   // milisegundos UTC
    val creadaEn: Long      // cuando se registro la donacion
)
