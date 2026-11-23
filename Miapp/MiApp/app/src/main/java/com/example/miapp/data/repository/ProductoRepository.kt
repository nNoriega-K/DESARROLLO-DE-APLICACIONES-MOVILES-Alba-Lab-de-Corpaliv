package com.example.miapp.data.repository

import com.example.miapp.R
import com.example.miapp.data.model.Producto

// Catalogo de productos. Para agregar otro producto basta con sumar un Producto a esta lista
// (y su imagen en res/drawable). El catalogo, la ficha y el carrito lo toman solos.
object ProductoRepository {

    val productos: List<Producto> = listOf(
        Producto(
            id = "bolsa-alba-lab",
            sku = "B-024",
            nombre = "Bolsa Alba Lab",
            precio = 4_000,
            descripcion = "Bolsa ecológica de algodón medidas 40x60cm. Lavable y reutilizable. " +
                    "Personalizada con frase alba lab «todos tenemos una luz que hacer brillar». " +
                    "Tamaño ideal para el supermercado.",
            categoria = "Otros",
            imagen = R.drawable.bolsa_alba_lab,
            disponibles = 5
        ),
        Producto(
            id = "difusor-colgante",
            sku = "N/D",
            nombre = "Difusor Colgante",
            precio = 7_500,
            descripcion = "Aromatizador de 8 ml con piedras naturales para usar en espacios " +
                    "reducidos como auto, closet, velador. Envase de vidrio transparente. " +
                    "(La forma del envase podría variar) Aromas: verbena limón, coco lavanda, " +
                    "alba, vainilla.",
            categoria = "Bienestar",
            imagen = R.drawable.difusor_colgante,
            tipoOpcion = "Aroma",
            opciones = listOf("Verbena limón", "Coco lavanda", "Alba", "Vainilla")
        )
    )
}
