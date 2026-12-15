package com.example.corpaliv.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// En pantallas anchas (telefono acostado, tablet) las listas y formularios no deben
// estirarse de lado a lado: se centran y se limitan a un ancho comodo de leer.
@Composable
fun ContenidoCentrado(
    modifier: Modifier = Modifier,
    anchoMaximo: Dp = 720.dp,
    contenido: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = anchoMaximo)
                .fillMaxSize(),
            content = contenido
        )
    }
}
