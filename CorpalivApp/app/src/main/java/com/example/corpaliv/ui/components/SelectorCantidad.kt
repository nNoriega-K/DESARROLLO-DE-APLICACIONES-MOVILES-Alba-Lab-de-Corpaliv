package com.example.corpaliv.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Botones  -  1  +  para elegir la cantidad. Se usa en la ficha del producto y en el carrito.
// "maximo" es lo mas que se puede pedir (el stock disponible).
@Composable
fun SelectorCantidad(
    cantidad: Int,
    maximo: Int,
    onCantidadChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OutlinedIconButton(
            onClick = { onCantidadChange(cantidad - 1) },
            enabled = cantidad > 1,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Quitar una unidad")
        }
        Text(
            text = cantidad.toString(),
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center
        )
        OutlinedIconButton(
            onClick = { onCantidadChange(cantidad + 1) },
            enabled = cantidad < maximo,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Agregar una unidad")
        }
    }
}
