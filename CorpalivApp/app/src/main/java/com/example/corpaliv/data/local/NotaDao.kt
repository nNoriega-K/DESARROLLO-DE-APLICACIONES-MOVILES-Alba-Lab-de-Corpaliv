package com.example.corpaliv.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.corpaliv.data.model.Nota
import kotlinx.coroutines.flow.Flow

// Las operaciones que se pueden hacer sobre la tabla "notas"
@Dao
interface NotaDao {

    // Flow: la lista se vuelve a emitir sola cada vez que la tabla cambia
    @Query("SELECT * FROM notas ORDER BY creadaEn DESC, id DESC")
    fun observarTodas(): Flow<List<Nota>>

    @Insert
    suspend fun insertar(nota: Nota): Long

    @Delete
    suspend fun eliminar(nota: Nota)
}
