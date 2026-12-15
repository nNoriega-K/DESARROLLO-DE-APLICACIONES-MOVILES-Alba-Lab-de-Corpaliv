package com.example.corpaliv.viewmodel

import com.example.corpaliv.data.model.ProductoErrores
import com.example.corpaliv.data.model.ProductoForm
import com.example.corpaliv.data.remote.ProductoRemoto

// Reglas del formulario de productos (pantalla de administracion).
// Son las mismas que revisa producto-service, asi el usuario ve el error antes de enviar.
object ProductoValidator {

    const val PRECIO_MAXIMO = 10_000_000
    const val DISPONIBLES_MAXIMO = 1_000_000

    fun validar(f: ProductoForm): ProductoErrores {
        val opciones = separarOpciones(f.opciones)
        val tipo = f.tipoOpcion.trim()
        return ProductoErrores(
            nombre = when {
                f.nombre.isBlank() -> "El nombre es obligatorio"
                f.nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
                f.nombre.trim().length > 255 -> "El nombre puede tener hasta 255 caracteres"
                else -> null
            },
            sku = if (f.sku.trim().length > 50) "El SKU puede tener hasta 50 caracteres" else null,
            precio = f.precio.toIntOrNull().let { precio ->
                when {
                    f.precio.isBlank() -> "El precio es obligatorio"
                    precio == null || precio <= 0 -> "El precio debe ser mayor que 0"
                    precio > PRECIO_MAXIMO -> "El precio máximo es \$10.000.000"
                    else -> null
                }
            },
            categoria = when {
                f.categoria.isBlank() -> "La categoría es obligatoria"
                f.categoria.trim().length > 100 -> "La categoría puede tener hasta 100 caracteres"
                else -> null
            },
            descripcion = if (f.descripcion.trim().length > 1000) {
                "La descripción puede tener hasta 1000 caracteres"
            } else null,
            disponibles = when {
                f.disponibles.isBlank() -> null
                f.disponibles.toIntOrNull() == null -> "Escribe solo números"
                f.disponibles.toInt() > DISPONIBLES_MAXIMO -> "Máximo 1.000.000 unidades"
                else -> null
            },
            tipoOpcion = when {
                tipo.length > 50 -> "Puede tener hasta 50 caracteres"
                tipo.isEmpty() && opciones.isNotEmpty() -> "Indica qué se elige, por ejemplo Aroma"
                else -> null
            },
            opciones = when {
                tipo.isNotEmpty() && opciones.isEmpty() -> "Escribe al menos una opción para \"$tipo\""
                opciones.any { ';' in it } -> "Una opción no puede tener \";\""
                opciones.joinToString(";").length > 500 -> "Son demasiadas opciones"
                else -> null
            }
        )
    }

    // "Alba, Vainilla ,, Coco" -> ["Alba", "Vainilla", "Coco"]
    fun separarOpciones(texto: String): List<String> =
        texto.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    // Formulario ya validado -> producto para enviar al backend
    fun aRemoto(f: ProductoForm, id: Long = 0): ProductoRemoto {
        val tipo = f.tipoOpcion.trim()
        return ProductoRemoto(
            id = id,
            sku = f.sku.trim().ifEmpty { "N/D" },
            nombre = f.nombre.trim(),
            precio = f.precio.toInt(),
            descripcion = f.descripcion.trim(),
            categoria = f.categoria.trim(),
            imagen = f.imagen,
            disponibles = f.disponibles.toIntOrNull(),
            tipoOpcion = tipo.ifEmpty { null },
            opciones = if (tipo.isEmpty()) emptyList() else separarOpciones(f.opciones)
        )
    }

    // Producto del backend -> formulario para editarlo
    fun aFormulario(p: ProductoRemoto) = ProductoForm(
        nombre = p.nombre,
        sku = if (p.sku == "N/D") "" else p.sku,
        precio = p.precio.toString(),
        categoria = p.categoria,
        descripcion = p.descripcion,
        imagen = p.imagen,
        disponibles = p.disponibles?.toString().orEmpty(),
        tipoOpcion = p.tipoOpcion.orEmpty(),
        opciones = p.opciones.joinToString(", ")
    )
}
