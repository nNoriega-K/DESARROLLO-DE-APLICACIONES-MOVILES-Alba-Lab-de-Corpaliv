package com.example.corpaliv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.model.IMAGENES_PRODUCTO
import com.example.corpaliv.data.model.ProductoErrores
import com.example.corpaliv.data.remote.ProductoRemoto
import com.example.corpaliv.ui.components.CampoDesplegable
import com.example.corpaliv.ui.components.CampoFormulario
import com.example.corpaliv.ui.components.CargandoDatos
import com.example.corpaliv.ui.components.ContenidoCentrado
import com.example.corpaliv.ui.components.ErrorDeCarga
import com.example.corpaliv.util.formatoPesos
import com.example.corpaliv.viewmodel.AdminProductosViewModel
import com.example.corpaliv.viewmodel.EdicionProducto
import com.example.corpaliv.viewmodel.EstadoCarga

// Administrar productos (solo ADMIN): lista del catalogo con editar y borrar, y formulario
// para crear o editar. Todo se guarda en producto-service (POST, PUT y DELETE /productos).
@Composable
fun AdminProductosScreen(
    modifier: Modifier = Modifier,
    viewModel: AdminProductosViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val edicion by viewModel.edicion.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    var porEliminar by remember { mutableStateOf<ProductoRemoto?>(null) }
    val avisos = remember { SnackbarHostState() }

    // Al abrir la pantalla se trae el catalogo actualizado
    LaunchedEffect(Unit) { viewModel.cargar() }

    // Cada aviso del ViewModel se muestra abajo y luego se limpia
    LaunchedEffect(mensaje) {
        mensaje?.let {
            avisos.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    // Con el formulario abierto, "atras" lo cierra en vez de salir de la pantalla
    BackHandler(enabled = edicion != null) { viewModel.cerrarFormulario() }

    Box(modifier = modifier.fillMaxSize()) {
        val formulario = edicion
        if (formulario != null) {
            FormularioProducto(edicion = formulario, viewModel = viewModel)
        } else {
            when (val e = estado) {
                EstadoCarga.Cargando -> CargandoDatos("Cargando productos...")
                is EstadoCarga.Error -> ErrorDeCarga(e.mensaje, onReintentar = viewModel::cargar)
                is EstadoCarga.Listo -> ListaAdmin(
                    productos = e.datos,
                    viewModel = viewModel,
                    onEliminar = { porEliminar = it }
                )
            }
        }

        SnackbarHost(hostState = avisos, modifier = Modifier.align(Alignment.BottomCenter))
    }

    porEliminar?.let { producto ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar producto") },
            text = {
                Text("¿Quieres eliminar \"${producto.nombre}\" del catálogo? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(producto)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun ListaAdmin(
    productos: List<ProductoRemoto>,
    viewModel: AdminProductosViewModel,
    onEliminar: (ProductoRemoto) -> Unit
) {
    ContenidoCentrado {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Administrar productos",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = viewModel::cargar) {
                            Icon(Icons.Default.Refresh, contentDescription = "Recargar productos")
                        }
                    }
                    Text("${productos.size} productos en el catálogo. Los cambios se ven en Productos al recargar.")
                    Button(onClick = viewModel::nuevo, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Nuevo producto")
                    }
                }
            }
            if (productos.isEmpty()) {
                item { Text("El catálogo está vacío. Crea el primer producto.") }
            }
            items(productos, key = { it.id }) { producto ->
                TarjetaAdmin(
                    producto = producto,
                    imagen = viewModel.imagenDe(producto),
                    onEditar = { viewModel.editar(producto) },
                    onEliminar = { onEliminar(producto) }
                )
            }
        }
    }
}

@Composable
private fun TarjetaAdmin(
    producto: ProductoRemoto,
    imagen: Int,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(imagen),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(producto.nombre, fontWeight = FontWeight.Bold)
                Text("${formatoPesos(producto.precio)} · ${producto.categoria}")
                Text(
                    text = producto.disponibles?.let { "$it disponibles" } ?: "Sin control de stock",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar ${producto.nombre}")
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar ${producto.nombre}")
            }
        }
    }
}

@Composable
private fun FormularioProducto(edicion: EdicionProducto, viewModel: AdminProductosViewModel) {
    val f = edicion.form
    val e = if (edicion.mostrarErrores) edicion.errores else ProductoErrores()
    val numeros = KeyboardOptions(keyboardType = KeyboardType.Number)

    ContenidoCentrado(anchoMaximo = 640.dp) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                if (edicion.esNuevo) "Nuevo producto" else "Editar producto",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.size(8.dp))

            CampoFormulario(
                value = f.nombre,
                onValueChange = { v -> viewModel.cambiar { it.copy(nombre = v.take(255)) } },
                label = "Nombre",
                error = e.nombre
            )
            CampoFormulario(
                value = f.precio,
                onValueChange = { v -> viewModel.cambiar { it.copy(precio = v.filter(Char::isDigit).take(8)) } },
                label = "Precio (CLP)",
                error = e.precio,
                keyboardOptions = numeros
            )
            CampoFormulario(
                value = f.categoria,
                onValueChange = { v -> viewModel.cambiar { it.copy(categoria = v.take(100)) } },
                label = "Categoría",
                error = e.categoria,
                ayuda = "Por ejemplo Bienestar, Hogar u Otros"
            )
            CampoFormulario(
                value = f.descripcion,
                onValueChange = { v -> viewModel.cambiar { it.copy(descripcion = v.take(1000)) } },
                label = "Descripción",
                error = e.descripcion,
                ayuda = "${f.descripcion.length}/1000",
                singleLine = false,
                minLines = 3
            )
            CampoFormulario(
                value = f.sku,
                onValueChange = { v -> viewModel.cambiar { it.copy(sku = v.take(50)) } },
                label = "SKU",
                error = e.sku,
                ayuda = "Opcional"
            )

            // La foto se elige entre las imagenes que ya trae la app
            val imagenActual = IMAGENES_PRODUCTO.firstOrNull { it.archivo == f.imagen }?.nombre ?: f.imagen
            CampoDesplegable(
                valor = imagenActual,
                opciones = IMAGENES_PRODUCTO.map { it.nombre },
                label = "Imagen",
                error = null,
                onSeleccion = { nombre ->
                    val archivo = IMAGENES_PRODUCTO.first { it.nombre == nombre }.archivo
                    viewModel.cambiar { it.copy(imagen = archivo) }
                },
                modifier = Modifier.fillMaxWidth()
            )

            CampoFormulario(
                value = f.disponibles,
                onValueChange = { v -> viewModel.cambiar { it.copy(disponibles = v.filter(Char::isDigit).take(7)) } },
                label = "Unidades disponibles",
                error = e.disponibles,
                ayuda = "Vacío = sin control de stock",
                keyboardOptions = numeros
            )
            CampoFormulario(
                value = f.tipoOpcion,
                onValueChange = { v -> viewModel.cambiar { it.copy(tipoOpcion = v.take(50)) } },
                label = "Qué se elige al comprar",
                error = e.tipoOpcion,
                ayuda = "Opcional, por ejemplo Aroma o Talla"
            )
            CampoFormulario(
                value = f.opciones,
                onValueChange = { v -> viewModel.cambiar { it.copy(opciones = v.take(500)) } },
                label = "Opciones",
                error = e.opciones,
                ayuda = "Separadas por coma, por ejemplo: Alba, Vainilla"
            )

            Spacer(Modifier.size(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = viewModel::cerrarFormulario,
                    enabled = !edicion.guardando,
                    modifier = Modifier.weight(1f)
                ) { Text("Cancelar") }
                Button(
                    onClick = viewModel::guardar,
                    enabled = !edicion.guardando,
                    modifier = Modifier.weight(1f)
                ) {
                    if (edicion.guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}
