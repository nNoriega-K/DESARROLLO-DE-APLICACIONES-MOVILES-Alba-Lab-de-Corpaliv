package com.example.corpaliv.ui.screens

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.model.CampoClave
import com.example.corpaliv.data.model.CampoPerfil
import com.example.corpaliv.data.remote.Perfil
import com.example.corpaliv.data.remote.ROL_ADMIN
import com.example.corpaliv.ui.components.CampoFormulario
import com.example.corpaliv.ui.components.CargandoDatos
import com.example.corpaliv.ui.components.ContenidoCentrado
import com.example.corpaliv.ui.components.ErrorAnimado
import com.example.corpaliv.ui.components.ErrorDeCarga
import com.example.corpaliv.ui.components.FotoPerfil
import com.example.corpaliv.ui.components.escalaAlPresionar
import com.example.corpaliv.viewmodel.EstadoCarga
import com.example.corpaliv.viewmodel.PerfilValidator
import com.example.corpaliv.viewmodel.PerfilViewModel

// Pantalla "Mi perfil": foto (camara o galeria), datos personales y cambio de contrasena.
// Solo dibuja: las reglas estan en PerfilValidator y las llamadas a auth-service en PerfilViewModel.
@Composable
fun PerfilScreen(
    modifier: Modifier = Modifier,
    viewModel: PerfilViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Al abrir la pantalla se piden los datos al servidor
    LaunchedEffect(Unit) { viewModel.cargar() }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    ContenidoCentrado(modifier, anchoMaximo = 560.dp) {
        when (val actual = estado) {
            is EstadoCarga.Cargando -> CargandoDatos("Cargando tu perfil...")
            is EstadoCarga.Error -> ErrorDeCarga(actual.mensaje, onReintentar = viewModel::cargar)
            is EstadoCarga.Listo -> ContenidoPerfil(actual.datos, viewModel)
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                .padding(16.dp)
        )
    }
}

@Composable
private fun ContenidoPerfil(perfil: Perfil, viewModel: PerfilViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------- Encabezado con la foto ----------
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FotoPerfil(tamano = 112.dp)
            Text(
                text = perfil.nombre.ifBlank { "Completa tu nombre" },
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = if (perfil.rol == ROL_ADMIN) "Administrador" else "Usuario",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Toca la foto para cambiarla con la cámara o la galería.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        TarjetaDatos(perfil, viewModel)
        TarjetaClave(viewModel)
    }
}

// ---------- Mis datos ----------
@Composable
private fun TarjetaDatos(perfil: Perfil, viewModel: PerfilViewModel) {
    val form by viewModel.form.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val guardando by viewModel.guardandoDatos.collectAsState()
    val errorServidor by viewModel.errorDatos.collectAsState()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Mis datos", style = MaterialTheme.typography.titleLarge)

            // El correo identifica la cuenta y sus donaciones: se muestra pero no se edita
            CampoFormulario(
                value = perfil.correo,
                onValueChange = {},
                label = "Correo electrónico",
                error = null,
                icono = Icons.Default.Email,
                ayuda = "El correo no se puede cambiar",
                readOnly = true
            )
            CampoFormulario(
                value = form.nombre,
                onValueChange = viewModel::actualizarNombre,
                label = "Nombre completo",
                error = errores.nombre,
                icono = Icons.Default.Person,
                ayuda = "Entre ${PerfilValidator.NOMBRE_MIN} y ${PerfilValidator.NOMBRE_MAX} letras",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                onPerdioFoco = { viewModel.tocar(CampoPerfil.Nombre) }
            )
            CampoFormulario(
                value = form.telefono,
                onValueChange = viewModel::actualizarTelefono,
                label = "Teléfono (opcional)",
                error = errores.telefono,
                icono = Icons.Default.Phone,
                ayuda = "Celular de ${PerfilValidator.TELEFONO_LARGO} dígitos, ej. 912345678",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Done
                ),
                onPerdioFoco = { viewModel.tocar(CampoPerfil.Telefono) }
            )

            ErrorAnimado(errorServidor)

            val interaccion = remember { MutableInteractionSource() }
            Button(
                onClick = viewModel::guardarDatos,
                enabled = !guardando,
                interactionSource = interaccion,
                modifier = Modifier
                    .fillMaxWidth()
                    .escalaAlPresionar(interaccion)
            ) {
                if (guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Guardar cambios")
                }
            }
        }
    }
}

// ---------- Cambiar contrasena ----------
@Composable
private fun TarjetaClave(viewModel: PerfilViewModel) {
    val form by viewModel.claveForm.collectAsState()
    val errores by viewModel.erroresClave.collectAsState()
    val cambiando by viewModel.cambiandoClave.collectAsState()
    val errorServidor by viewModel.errorClave.collectAsState()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Cambiar contraseña", style = MaterialTheme.typography.titleLarge)

            CampoFormulario(
                value = form.actual,
                onValueChange = viewModel::actualizarClaveActual,
                label = "Contraseña actual",
                error = errores.actual,
                icono = Icons.Default.Lock,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                onPerdioFoco = { viewModel.tocar(CampoClave.Actual) }
            )
            CampoFormulario(
                value = form.nueva,
                onValueChange = viewModel::actualizarClaveNueva,
                label = "Nueva contraseña",
                error = errores.nueva,
                icono = Icons.Default.Key,
                ayuda = "Mínimo ${PerfilValidator.CLAVE_MIN} caracteres",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                onPerdioFoco = { viewModel.tocar(CampoClave.Nueva) }
            )
            CampoFormulario(
                value = form.confirmacion,
                onValueChange = viewModel::actualizarConfirmacion,
                label = "Repite la nueva contraseña",
                error = errores.confirmacion,
                icono = Icons.Default.Key,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                onPerdioFoco = { viewModel.tocar(CampoClave.Confirmacion) }
            )

            ErrorAnimado(errorServidor)

            val interaccion = remember { MutableInteractionSource() }
            OutlinedButton(
                onClick = viewModel::cambiarClave,
                enabled = !cambiando,
                interactionSource = interaccion,
                modifier = Modifier
                    .fillMaxWidth()
                    .escalaAlPresionar(interaccion)
            ) {
                if (cambiando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Cambiar contraseña")
                }
            }
        }
    }
}
