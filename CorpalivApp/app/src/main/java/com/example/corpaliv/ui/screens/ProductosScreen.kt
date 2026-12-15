package com.example.corpaliv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.model.Producto
import com.example.corpaliv.ui.components.CampoDesplegable
import com.example.corpaliv.ui.components.CargandoDatos
import com.example.corpaliv.ui.components.ErrorDeCarga
import com.example.corpaliv.ui.components.ContenidoCentrado
import com.example.corpaliv.ui.components.SelectorCantidad
import com.example.corpaliv.ui.components.escalaAlPresionar
import com.example.corpaliv.util.formatoPesos
import com.example.corpaliv.util.textoUnidades
import com.example.corpaliv.viewmodel.CarritoOperaciones
import com.example.corpaliv.viewmodel.CarritoViewModel
import com.example.corpaliv.viewmodel.EstadoCarga
import com.example.corpaliv.viewmodel.ProductosViewModel

// Desde este ancho el catalogo pasa de 2 a 3 columnas y la ficha se acomoda en 2 columnas
// (imagen a la izquierda, datos a la derecha). Es el mismo limite que usa Donaciones.
private val ANCHO_DOS_COLUMNAS = 720.dp

// Color del fondo de la foto (el mismo gris claro de la imagen, para que no se vea el borde)
private val FONDO_FOTO = Color(0xFFF8F8F8)

// Proporcion de las fotos de producto (700 x 900)
private const val PROPORCION_FOTO = 700f / 900f

// Productos tiene dos "paginas": primero el catalogo (foto, categoria, precio y nombre)
// y, al tocar un producto, su ficha con la descripcion y el boton para comprar.
@Composable
fun ProductosScreen(
    modifier: Modifier = Modifier,
    onIrAlCarrito: () -> Unit = {},
    carritoViewModel: CarritoViewModel = viewModel(),
    productosViewModel: ProductosViewModel = viewModel()
) {
    // El catalogo viene de producto-service (a traves del api-gateway)
    val estado by productosViewModel.estado.collectAsState()
    val productos = when (val e = estado) {
        is EstadoCarga.Listo -> e.datos
        else -> emptyList()
    }

    // Se descarga al abrir la pantalla. Si antes fallo (por ejemplo, el token vencio y el
    // usuario volvio a iniciar sesion), se intenta de nuevo automaticamente.
    LaunchedEffect(Unit) { productosViewModel.cargarSiHaceFalta() }

    // rememberSaveable: la ficha abierta no se pierde al rotar el telefono
    var idSeleccionado by rememberSaveable { mutableStateOf<String?>(null) }

    val itemsCarrito by carritoViewModel.items.collectAsState()
    val unidades by carritoViewModel.unidades.collectAsState()
    val total by carritoViewModel.total.collectAsState()
    val aviso by carritoViewModel.avisoAgregado.collectAsState()

    val seleccionado = idSeleccionado?.let { id ->
        productos.firstOrNull { it.id == id }
    }

    // Con la ficha abierta, "atras" vuelve al catalogo en vez de salir de la pantalla
    BackHandler(enabled = seleccionado != null) { idSeleccionado = null }

    AnimatedContent(
        targetState = seleccionado,
        modifier = modifier.fillMaxSize(),
        transitionSpec = {
            fadeIn(tween(250, delayMillis = 60)) togetherWith fadeOut(tween(150))
        },
        label = "catalogoYFicha"
    ) { producto ->
        if (producto == null) {
            when (val e = estado) {
                EstadoCarga.Cargando -> CargandoDatos("Cargando productos...")
                is EstadoCarga.Error -> ErrorDeCarga(e.mensaje, onReintentar = productosViewModel::cargar)
                is EstadoCarga.Listo -> Catalogo(
                    productos = e.datos,
                    onProductoClick = { idSeleccionado = it.id },
                    onRecargar = productosViewModel::cargar
                )
            }
        } else {
            FichaProducto(
                producto = producto,
                enCarrito = CarritoOperaciones.cantidadDeProducto(itemsCarrito, producto.id),
                onVolver = { idSeleccionado = null },
                onAgregar = { cantidad, opcion ->
                    carritoViewModel.agregar(producto, cantidad, opcion)
                }
            )
        }
    }

    // ---------- Aviso al añadir: permite seguir comprando o ir al carrito a pagar ----------
    aviso?.let { a ->
        AlertDialog(
            onDismissRequest = carritoViewModel::cerrarAviso,
            icon = {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Añadido al carrito") },
            text = {
                Text(
                    "Agregaste ${textoUnidades(a.cantidad)} de ${a.nombre}." +
                            "\n\nTu carrito tiene ${textoUnidades(unidades)} " +
                            "por un total de ${formatoPesos(total)}."
                )
            },
            confirmButton = {
                Button(onClick = {
                    carritoViewModel.cerrarAviso()
                    onIrAlCarrito()
                }) { Text("Ver carrito") }
            },
            dismissButton = {
                TextButton(onClick = carritoViewModel::cerrarAviso) { Text("Seguir comprando") }
            }
        )
    }
}

// ---------------------------------------------------------------------------------
// Pagina 1: catalogo. Una tarjeta por producto con foto, categoria, precio y nombre.
// ---------------------------------------------------------------------------------

@Composable
private fun Catalogo(
    productos: List<Producto>,
    onProductoClick: (Producto) -> Unit,
    onRecargar: () -> Unit
) {
    ContenidoCentrado(anchoMaximo = 1000.dp) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columnas = if (maxWidth >= ANCHO_DOS_COLUMNAS) 3 else 2

            LazyVerticalGrid(
                columns = GridCells.Fixed(columnas),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // El titulo ocupa todo el ancho de la grilla
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        // Recargar: trae otra vez el catalogo del backend (por ejemplo, despues de
                        // que el administrador agrega, edita o borra un producto)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Productos",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onRecargar) {
                                Icon(Icons.Default.Refresh, contentDescription = "Recargar productos")
                            }
                        }
                        Text("Con tu compra apoyas el trabajo de Alba Lab. Toca un producto para ver el detalle.")
                    }
                }
                items(productos, key = { it.id }) { producto ->
                    TarjetaProducto(producto, onClick = { onProductoClick(producto) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaProducto(producto: Producto, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(producto.imagen),
            contentDescription = producto.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PROPORCION_FOTO)
        )
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = producto.categoria,
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic
            )
            Text(formatoPesos(producto.precio), style = MaterialTheme.typography.titleMedium)
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ---------------------------------------------------------------------------------
// Pagina 2: ficha del producto. En pantalla ancha: imagen | datos. En vertical: imagen arriba.
// ---------------------------------------------------------------------------------

@Composable
private fun FichaProducto(
    producto: Producto,
    enCarrito: Int,
    onVolver: () -> Unit,
    onAgregar: (cantidad: Int, opcion: String?) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val dosColumnas = maxWidth >= ANCHO_DOS_COLUMNAS

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = if (dosColumnas) 1000.dp else 640.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TextButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Volver a productos")
                }

                if (dosColumnas) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        ImagenProducto(producto, Modifier.weight(1f))
                        InfoProducto(producto, enCarrito, onAgregar, Modifier.weight(1f))
                    }
                } else {
                    ImagenProducto(producto, Modifier.fillMaxWidth())
                    InfoProducto(producto, enCarrito, onAgregar, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ImagenProducto(producto: Producto, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = FONDO_FOTO)
    ) {
        Image(
            painter = painterResource(producto.imagen),
            contentDescription = producto.nombre,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PROPORCION_FOTO)
        )
    }
}

@Composable
private fun InfoProducto(
    producto: Producto,
    enCarrito: Int,
    onAgregar: (cantidad: Int, opcion: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    // Lo que todavia se puede agregar: el maximo por compra menos lo que ya esta en el carrito
    val restante = (producto.maximoPorCompra - enCarrito).coerceAtLeast(0)

    var cantidad by rememberSaveable(producto.id) { mutableStateOf(1) }
    val cantidadValida = cantidad.coerceIn(1, maxOf(1, restante))

    // Aroma (u otra opcion) elegida: obligatoria cuando el producto tiene opciones
    var opcion by rememberSaveable(producto.id) { mutableStateOf<String?>(null) }
    val falta = producto.requiereOpcion && opcion == null

    val interaccion = remember { MutableInteractionSource() }
    val verde = if (isSystemInDarkTheme()) Color(0xFF81C784) else Color(0xFF2E7D32)

    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(producto.nombre, style = MaterialTheme.typography.headlineMedium)
            HorizontalDivider()
            Text(formatoPesos(producto.precio), style = MaterialTheme.typography.headlineLarge)
            Text(producto.descripcion)

            // Solo se muestra el stock si el producto lo controla
            if (producto.disponibles != null) {
                Text(
                    text = if (producto.agotado) "Agotado" else "${producto.disponibles} disponibles",
                    color = verde,
                    fontWeight = FontWeight.Bold
                )
            }

            if (producto.requiereOpcion) {
                CampoDesplegable(
                    valor = opcion ?: "",
                    opciones = producto.opciones,
                    label = producto.tipoOpcion ?: "Opción",
                    error = null,
                    onSeleccion = { opcion = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (enCarrito > 0) {
                Text(
                    text = "Ya tienes ${textoUnidades(enCarrito)} en tu carrito.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SelectorCantidad(
                    cantidad = cantidadValida,
                    maximo = restante,
                    onCantidadChange = { cantidad = it }
                )
                Button(
                    onClick = {
                        onAgregar(cantidadValida, opcion)
                        cantidad = 1
                    },
                    enabled = restante > 0 && !falta && !producto.agotado,
                    interactionSource = interaccion,
                    modifier = Modifier
                        .weight(1f)
                        .escalaAlPresionar(interaccion)
                ) {
                    Text(
                        when {
                            producto.agotado -> "AGOTADO"
                            restante == 0 -> "MÁXIMO EN EL CARRITO"
                            falta -> "ELIGE UNA OPCIÓN"
                            else -> "AÑADIR AL CARRITO"
                        }
                    )
                }
            }

            HorizontalDivider()
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("SKU: ") }
                    append(producto.sku)
                }
            )
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Categoría: ") }
                    append(producto.categoria)
                }
            )
        }
    }
}
