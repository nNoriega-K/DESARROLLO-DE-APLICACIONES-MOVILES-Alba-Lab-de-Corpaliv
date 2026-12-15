package com.example.corpaliv.data.repository

import com.example.corpaliv.data.local.NotaDao
import com.example.corpaliv.data.model.Nota
import com.example.corpaliv.data.model.NotaForm
import kotlinx.coroutines.flow.Flow

// Unico punto de acceso a las notas guardadas.
// El ViewModel habla con este repositorio y no con la base de datos directamente.
class NotaRepository(private val dao: NotaDao) {

    val notas: Flow<List<Nota>> = dao.observarTodas()

    suspend fun guardar(form: NotaForm) {
        dao.insertar(
            Nota(
                titulo = form.titulo.trim(),
                contenido = form.contenido.trim(),
                creadaEn = System.currentTimeMillis()
            )
        )
    }

    suspend fun eliminar(nota: Nota) = dao.eliminar(nota)
}
