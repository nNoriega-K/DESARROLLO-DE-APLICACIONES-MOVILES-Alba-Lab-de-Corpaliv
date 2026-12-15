package com.example.corpaliv.ui

// Cada pantalla de la app con el titulo que se muestra arriba y en el menu deslizante.
// Para agregar una pantalla nueva: sumar una linea aqui y un caso en el "when" de App.kt
enum class Pantalla(val titulo: String) {
    Inicio("Inicio"),
    Nosotros("Nosotros"),
    Productos("Productos"),
    Carrito("Carrito"),
    Donaciones("Donaciones"),
    Historial("Historial"),
    Notas("Notas"),
    // Ver y modificar el perfil (nombre, telefono, foto y contrasena). Pide sesion.
    Perfil("Mi perfil"),
    // Solo aparece en el menu para el rol ADMIN (ver App.kt)
    Administrar("Administrar productos")
}
