package com.example.corpaliv.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.model.ItemCarrito
import com.example.corpaliv.ui.components.ContenidoCentrado
import com.example.corpaliv.ui.components.EquivalenciaMoneda
import com.example.corpaliv.ui.components.SelectorCantidad
import com.example.corpaliv.ui.components.escalaAlPresionar
import com.example.corpaliv.util.formatoPesos
import com.example.corpaliv.util.textoUnidades
import com.example.corpaliv.viewmodel.CarritoOperaciones
import com.example.corpaliv.viewmodel.CarritoViewModel

// Mismo limite que Productos y Donaciones: desde este ancho se usan 2 columnas
private val ANCHO_DOS_COLUMNAS = 720.dp

@Composable
fun CarritoScreen(
    modifier: Modifier = Modifier,
    onSeguirComprando: () -> Unit = {},
    viewModel: CarritoViewModel = viewModel()
) {
    val items by viewModel.items.collectAsState()
    val unidades by viewModel.unidades.collectAsState()
    val total by viewModel.total.collectAsState()
    val procesando by viewModel.procesando.collectAsState()
    val compra by viewModel.compraConfirmada.collectAsState()

    ContenidoCentrado(modifier, anchoMaximo = 1000.dp) {
        if (items.isEmpty()) {
            CarritoVacio(onSeguirComprando)
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val dosColumnas = maxWidth >= ANCHO_DOS_COLUMNAS

                if (dosColumnas) {
                    // Horizontal: productos a la izquierda, resumen y boton de compra a la derecha
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Encabezado(unidades)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(items, key = { it.clave }) { item ->
                                    FilaCarrito(
                                        item = item,
                                        maximo = CarritoOperaciones.maximoPara(items, item),
                                        onCambiarCantidad = { viewModel.cambiarCantidad(item.clave, it) },
                                        onQuitar = { viewModel.quitar(item.clave) }
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                ResumenCompra(
                                    unidades = unidades,
                                    total = total,
                                    procesando = procesando,
                                    onComprar = viewModel::comprar,
                                    onSeguirComprando = onSeguirComprando
                                )
                            }
                        }
                    }
                } else {
                    // Vertical: todo en una sola lista, con el resumen al final
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { Encabezado(unidades) }
                        items(items, key = { it.clave }) { item ->
                            FilaCarrito(
                                item = item,
                                maximo = CarritoOperaciones.maximoPara(items, item),
                                onCambiarCantidad = { viewModel.cambiarCantidad(item.clave, it) },
                                onQuitar = { viewModel.quitar(item.clave) }
                            )
                        }
                        item {
                            ResumenCompra(
                                unidades = unidades,
                                total = total,
                                procesando = procesando,
                                onComprar = viewModel::comprar,
                                onSeguirComprando = onSeguirComprando
                            )
                        }
                    }
                }
            }
        }
    }

    // ---------- Confirmacion de la compra simulada ----------
    compra?.let { c ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarCompra,
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("¡Gracias por tu compra!") },
            text = {
                Text(
                    "Registramos tu compra de ${textoUnidades(c.unidades)} " +
                            "por un total de ${formatoPesos(c.total)}." +
                            "\n\nEsto es una simulación: no se realizó ningún cobro."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::cerrarCompra) { Text("Listo") }
            }
        )
    }
}

@Composable
private fun Encabezado(unidades: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Carrito de compras", style = MaterialTheme.typography.headlineMedium)
        Text("${textoUnidades(unidades)} en tu carrito")
    }
}

// Pantalla cuando no hay nada en el carrito
@Composable
private fun CarritoVacio(onSeguirComprando: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ShoppingCart,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.size(8.dp))
        Text("Tu carrito está vacío", style = MaterialTheme.typography.titleMedium)
        Text("Agrega productos para pasar a comprar.")
        Spacer(Modifier.size(16.dp))
        Button(onClick = onSeguirComprando) { Text("Ver productos") }
    }
}

// Un producto del carrito: foto, nombre, precio, cantidad, subtotal y boton para quitarlo
@Composable
private fun FilaCarrito(
    item: ItemCarrito,
    maximo: Int,
    onCambiarCantidad: (Int) -> Unit,
    onQuitar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(item.producto.imagen),
                contentDescription = item.producto.nombre,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF8F8F8))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(item.producto.nombre, style = MaterialTheme.typography.titleMedium)
                if (item.opcion != null) {
                    Text(
                        "${item.producto.tipoOpcion ?: "Opción"}: ${item.opcion}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    "${formatoPesos(item.producto.precio)} c/u",
                    style = MaterialTheme.typography.bodySmall
                )
                SelectorCantidad(
                    cantidad = item.cantidad,
                    maximo = maximo,
                    onCantidadChange = onCambiarCantidad
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onQuitar) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Quitar ${item.producto.nombre} del carrito"
                    )
                }
                Text(
                    formatoPesos(item.subtotal),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

// Total a pagar y boton "Pasar a comprar" (simulado)
@Composable
private fun ResumenCompra(
    unidades: Int,
    total: Int,
    procesando: Boolean,
    onComprar: () -> Unit,
    onSeguirComprando: () -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Resumen de compra", style = MaterialTheme.typography.titleLarge)
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Productos")
                Text(textoUnidades(unidades))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", style = MaterialTheme.typography.titleMedium)
                Text(
                    formatoPesos(total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            // API externa: el total tambien en dolares y euros
            EquivalenciaMoneda(montoClp = total)
            Button(
                onClick = onComprar,
                enabled = !procesando,
                interactionSource = interaccion,
                modifier = Modifier
                    .fillMaxWidth()
                    .escalaAlPresionar(interaccion)
            ) {
                if (procesando) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Procesando...")
                } else {
                    Text("PASAR A COMPRAR")
                }
            }
            TextButton(
                onClick = onSeguirComprando,
                enabled = !procesando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Seguir comprando")
            }
            Text(
                "Esto es una simulación: no se realizará ningún cobro.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
