package com.example.corpaliv.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.ui.components.AppDrawer
import com.example.corpaliv.ui.components.AppTopBar
import com.example.corpaliv.ui.screens.AdminProductosScreen
import com.example.corpaliv.ui.screens.CarritoScreen
import com.example.corpaliv.ui.screens.DonacionesScreen
import com.example.corpaliv.ui.screens.HistorialScreen
import com.example.corpaliv.ui.screens.InicioScreen
import com.example.corpaliv.ui.screens.NosotrosScreen
import com.example.corpaliv.ui.screens.NotasScreen
import com.example.corpaliv.ui.screens.PerfilScreen
import com.example.corpaliv.ui.screens.ProductosScreen
import com.example.corpaliv.ui.screens.RequiereSesion
import com.example.corpaliv.data.local.Sesion
import com.example.corpaliv.data.remote.ROL_ADMIN
import com.example.corpaliv.viewmodel.CarritoViewModel

private const val DURACION_TRANSICION_MS = 320

@Composable
fun App() {
    // rememberSaveable: la pantalla actual no se pierde al rotar el telefono
    var pantallaActual by rememberSaveable { mutableStateOf(Pantalla.Inicio) }

    // Es el mismo CarritoViewModel que usan Productos y Carrito: viewModel() entrega
    // siempre el de la Activity. Aqui solo se lee la cantidad para el icono de la barra.
    val carritoViewModel: CarritoViewModel = viewModel()
    val unidadesCarrito by carritoViewModel.unidades.collectAsState()

    // Correo del usuario con sesion iniciada (null = sin sesion)
    val correoSesion by Sesion.correo.collectAsState()
    val esAdmin = Sesion.rol.collectAsState().value == ROL_ADMIN

    // "Administrar productos" solo aparece en el menu para el administrador
    val pantallasMenu = Pantalla.entries.filter { it != Pantalla.Administrar || esAdmin }

    AppDrawer(
        pantallaActual = pantallaActual,
        pantallas = pantallasMenu,
        onPantallaSeleccionada = { pantallaActual = it },
        correoSesion = correoSesion,
        onCerrarSesion = { Sesion.cerrar() }
    ) { abrirMenu ->
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppTopBar(
                    titulo = pantallaActual.titulo,
                    onMenuClick = abrirMenu,
                    cantidadCarrito = unidadesCarrito,
                    onCarritoClick = { pantallaActual = Pantalla.Carrito }
                )
            }
        ) { innerPadding ->
            // Transicion entre pantallas: la pantalla actual sale y la nueva entra deslizandose
            // y desvaneciendose. Si se avanza en el menu (Inicio -> Notas) entra por la derecha;
            // si se retrocede (Notas -> Inicio) entra por la izquierda.
            AnimatedContent(
                targetState = pantallaActual,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                transitionSpec = {
                    val haciaAdelante = targetState.ordinal > initialState.ordinal
                    val sentido = if (haciaAdelante) 1 else -1

                    (fadeIn(tween(DURACION_TRANSICION_MS, delayMillis = 60)) +
                            slideInHorizontally(tween(DURACION_TRANSICION_MS)) { sentido * it / 4 }) togetherWith
                            (fadeOut(tween(DURACION_TRANSICION_MS / 2)) +
                                    slideOutHorizontally(tween(DURACION_TRANSICION_MS)) { -sentido * it / 4 })
                },
                label = "transicionPantallas"
            ) { pantalla ->
                // Se usa "pantalla" (y no pantallaActual) para que la que sale siga mostrando su contenido
                when (pantalla) {
                    Pantalla.Inicio -> InicioScreen(onVerServicios = { pantallaActual = Pantalla.Nosotros })
                    Pantalla.Nosotros -> NosotrosScreen()
                    // Estas tres hablan con el backend: piden iniciar sesion si no hay token
                    Pantalla.Productos -> RequiereSesion("Inicia sesión para ver el catálogo de Alba Lab.") {
                        ProductosScreen(onIrAlCarrito = { pantallaActual = Pantalla.Carrito })
                    }
                    Pantalla.Carrito -> CarritoScreen(
                        onSeguirComprando = { pantallaActual = Pantalla.Productos }
                    )
                    Pantalla.Donaciones -> RequiereSesion("Inicia sesión para registrar tu donación.") {
                        DonacionesScreen()
                    }
                    Pantalla.Historial -> RequiereSesion("Inicia sesión para ver tus donaciones.") {
                        HistorialScreen()
                    }
                    Pantalla.Notas -> NotasScreen()
                    Pantalla.Perfil -> RequiereSesion("Inicia sesión para ver y modificar tu perfil.") {
                        PerfilScreen()
                    }
                    Pantalla.Administrar -> RequiereSesion("Inicia sesión con la cuenta de administrador.") {
                        if (esAdmin) {
                            AdminProductosScreen()
                        } else {
                            Text(
                                "Esta pantalla es solo para el administrador.",
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
