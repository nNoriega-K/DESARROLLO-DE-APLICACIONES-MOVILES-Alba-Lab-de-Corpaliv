package com.example.corpaliv.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.corpaliv.R
import com.example.corpaliv.ui.Pantalla
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Si la pantalla tiene menos de esta altura (telefono acostado) la cabecera se hace mas chica
private const val ALTURA_COMPACTA_DP = 500

@Composable
fun AppDrawer(
    pantallaActual: Pantalla,
    onPantallaSeleccionada: (Pantalla) -> Unit,
    pantallas: List<Pantalla> = Pantalla.entries,
    correoSesion: String? = null,
    onCerrarSesion: () -> Unit = {},
    contenido: @Composable (abrirMenu: () -> Unit) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                // Todo el contenido del menu hace scroll: con el telefono acostado
                // la pantalla es baja y antes solo se veian los primeros items.
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    // Cuando el menu se abre, la cabecera y cada opcion entran una tras otra
                    val menuAbierto = drawerState.targetValue == DrawerValue.Open

                    EntradaEscalonada(indice = 0, activo = menuAbierto) {
                        CabeceraMenu()
                    }

                    // Un item por cada pantalla del menu (Administrar solo para ADMIN)
                    pantallas.forEachIndexed { indice, pantalla ->
                        EntradaEscalonada(indice = indice + 1, activo = menuAbierto) {
                            NavigationDrawerItem(
                                label = { Text(pantalla.titulo) },
                                selected = pantallaActual == pantalla,
                                onClick = {
                                    onPantallaSeleccionada(pantalla)
                                    scope.launch { drawerState.close() }
                                },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                        }
                    }

                    // Sesion del backend: quien ingreso y opcion para salir
                    if (correoSesion != null) {
                        EntradaEscalonada(indice = pantallas.size + 1, activo = menuAbierto) {
                            Column {
                                HorizontalDivider(Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                                Text(
                                    text = "Sesión: $correoSesion",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 4.dp)
                                )
                                NavigationDrawerItem(
                                    label = { Text("Cerrar sesión") },
                                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                                    selected = false,
                                    onClick = {
                                        onCerrarSesion()
                                        scope.launch { drawerState.close() }
                                    },
                                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                )
                            }
                        }
                    }
                }
            }
        }
    ) {
        contenido {
            scope.launch { drawerState.open() }
        }
    }
}

// Animacion de entrada: cuando "activo" pasa a true, el contenido aparece desvaneciendose
// y deslizandose desde la izquierda, con un retraso segun su posicion (indice) para que
// las opciones entren una despues de otra. Reserva su espacio desde el inicio,
// asi el menu no "salta" mientras se anima.
@Composable
private fun EntradaEscalonada(
    indice: Int,
    activo: Boolean,
    contenido: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(activo) {
        if (activo) {
            delay(80L + indice * 45L)
            visible = true
        } else {
            visible = false
        }
    }

    val progreso by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "entradaEscalonada"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = progreso
                translationX = (1f - progreso) * -32.dp.toPx()
            }
    ) {
        contenido()
    }
}

// Foto de perfil + logo. En vertical va apilado; en horizontal (poca altura) va en una fila
// mas chica para dejar espacio a las opciones del menu.
@Composable
private fun CabeceraMenu() {
    val compacta = LocalConfiguration.current.screenHeightDp < ALTURA_COMPACTA_DP

    if (compacta) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FotoPerfil(tamano = 64.dp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LogoYNombre(tamanoLogo = 32)
                Text(
                    text = "Toca la foto para cambiarla",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FotoPerfil()
            Text(
                text = "Toca la foto para cambiarla",
                style = MaterialTheme.typography.bodySmall
            )
            LogoYNombre(tamanoLogo = 40)
        }
    }
}

@Composable
private fun LogoYNombre(tamanoLogo: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.logo_voluntario),
            contentDescription = "Logo",
            modifier = Modifier.size(tamanoLogo.dp)
        )
        Text("CORPALIV")
    }
}
