package com.example.corpaliv.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Una nota tal como se guarda en la base de datos (tabla "notas")
@Entity(tableName = "notas")
data class Nota(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titulo: String,
    val contenido: String,
    val creadaEn: Long      // milisegundos: cuando se creo la nota
)
