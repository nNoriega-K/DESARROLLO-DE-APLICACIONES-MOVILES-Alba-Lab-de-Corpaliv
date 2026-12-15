package com.example.corpaliv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.local.Sesion
import com.example.corpaliv.ui.components.CampoFormulario
import com.example.corpaliv.ui.components.ContenidoCentrado
import com.example.corpaliv.ui.components.ErrorAnimado
import com.example.corpaliv.viewmodel.SesionViewModel

// Muestra "contenido" solo si hay sesion. Si no, muestra el formulario de ingreso en su lugar.
// Se usa en las pantallas que hablan con el backend (Productos, Donaciones, Historial):
// Inicio, Nosotros y Notas siguen abiertas para cualquiera.
@Composable
fun RequiereSesion(motivo: String, contenido: @Composable () -> Unit) {
    val token by Sesion.token.collectAsState()
    if (token == null) {
        SesionScreen(motivo = motivo)
    } else {
        contenido()
    }
}

// Formulario de ingreso / creacion de cuenta contra auth-service.
// Desde aqui se abre "Olvide mi contrasena" (RecuperarClaveScreen, contra recuperacion-service).
@Composable
fun SesionScreen(
    motivo: String,
    modifier: Modifier = Modifier,
    viewModel: SesionViewModel = viewModel()
) {
    val form by viewModel.form.collectAsState()

    // rememberSaveable: si se gira el telefono, sigue en la pantalla de recuperacion
    var recuperando by rememberSaveable { mutableStateOf(false) }
    if (recuperando) {
        RecuperarClaveScreen(
            correoInicial = form.correo,
            onVolver = { correo ->
                viewModel.usarCorreoRecuperado(correo)
                recuperando = false
            },
            modifier = modifier
        )
        return
    }

    val procesando by viewModel.procesando.collectAsState()
    val error by viewModel.error.collectAsState()

    ContenidoCentrado(modifier, anchoMaximo = 520.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (form.creandoCuenta) "Crear cuenta" else "Iniciar sesión",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(motivo)

            CampoFormulario(
                value = form.correo,
                onValueChange = viewModel::actualizarCorreo,
                label = "Correo electrónico",
                error = null,
                icono = Icons.Default.Email,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )
            CampoFormulario(
                value = form.clave,
                onValueChange = viewModel::actualizarClave,
                label = "Contraseña",
                error = null,
                icono = Icons.Default.Lock,
                ayuda = if (form.creandoCuenta) {
                    "Mínimo ${SesionViewModel.CLAVE_MINIMA} caracteres"
                } else null,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            ErrorAnimado(error)

            Button(
                onClick = viewModel::enviar,
                enabled = !procesando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (procesando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (form.creandoCuenta) "Crear cuenta e ingresar" else "Ingresar")
                }
            }

            if (!form.creandoCuenta) {
                TextButton(
                    onClick = { recuperando = true },
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("¿Olvidaste tu contraseña?")
                }
            }

            TextButton(
                onClick = viewModel::cambiarModo,
                enabled = !procesando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (form.creandoCuenta) "¿Ya tienes cuenta? Inicia sesión"
                    else "¿No tienes cuenta? Créala aquí"
                )
            }
        }
    }
}
