package com.example.corpaliv.data.repository

import android.content.Context
import com.example.corpaliv.R
import com.example.corpaliv.data.model.Producto
import com.example.corpaliv.data.remote.Backend
import com.example.corpaliv.data.remote.ProductoApi
import com.example.corpaliv.data.remote.ProductoRemoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Catalogo de productos: ahora se descarga de producto-service.
// Para agregar un producto basta con insertarlo en el backend (POST /productos);
// si su "imagen" coincide con un archivo de res/drawable, la app la muestra.
class ProductoRepository(
    context: Context,
    private val api: ProductoApi = Backend.productos
) {
    private val appContext = context.applicationContext

    suspend fun cargar(): List<Producto> = withContext(Dispatchers.IO) {
        api.listar().map { it.aProducto() }
    }

    // ---- Administracion (solo ADMIN). Trabaja con ProductoRemoto porque necesita el nombre de la imagen. ----

    suspend fun listarParaAdministrar(): List<ProductoRemoto> =
        withContext(Dispatchers.IO) { api.listar() }

    suspend fun crear(producto: ProductoRemoto): ProductoRemoto =
        withContext(Dispatchers.IO) { api.crear(producto) }

    suspend fun actualizar(producto: ProductoRemoto): ProductoRemoto =
        withContext(Dispatchers.IO) { api.actualizar(producto) }

    suspend fun eliminar(id: Long) = withContext(Dispatchers.IO) { api.eliminar(id) }

    // Para mostrar la foto en la lista de administracion
    fun imagenDe(producto: ProductoRemoto): Int = imagenLocal(producto.imagen)

    private fun ProductoRemoto.aProducto() = Producto(
        id = id.toString(),
        sku = sku,
        nombre = nombre,
        precio = precio,
        descripcion = descripcion,
        categoria = categoria,
        imagen = imagenLocal(imagen),
        disponibles = disponibles,
        tipoOpcion = tipoOpcion,
        opciones = opciones
    )

    // "bolsa_alba_lab" -> R.drawable.bolsa_alba_lab. Si la app no tiene esa imagen, usa el logo de Alba Lab.
    private fun imagenLocal(nombre: String): Int {
        if (nombre.isBlank()) return R.drawable.logo_voluntario
        @Suppress("DiscouragedApi")
        val id = appContext.resources.getIdentifier(nombre, "drawable", appContext.packageName)
        return if (id != 0) id else R.drawable.logo_voluntario
    }
}
