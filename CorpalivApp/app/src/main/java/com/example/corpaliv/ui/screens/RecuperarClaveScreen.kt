package com.example.corpaliv.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.model.CampoRecuperar
import com.example.corpaliv.data.model.PasoRecuperacion
import com.example.corpaliv.ui.components.CampoFormulario
import com.example.corpaliv.ui.components.ContenidoCentrado
import com.example.corpaliv.ui.components.ErrorAnimado
import com.example.corpaliv.ui.components.escalaAlPresionar
import com.example.corpaliv.viewmodel.RecuperarClaveValidator
import com.example.corpaliv.viewmodel.RecuperarClaveViewModel

// "Olvide mi contrasena" en dos pasos, con una transicion al pasar de uno a otro.
// - correoInicial: lo que el usuario ya habia escrito en el login
// - onVolver: vuelve al login con el correo listo para iniciar sesion
// Solo dibuja: las reglas estan en RecuperarClaveValidator y las llamadas en RecuperarClaveViewModel.
@Composable
fun RecuperarClaveScreen(
    correoInicial: String,
    onVolver: (correo: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecuperarClaveViewModel = viewModel()
) {
    val paso by viewModel.paso.collectAsState()
    val form by viewModel.form.collectAsState()

    LaunchedEffect(Unit) { viewModel.usarCorreo(correoInicial) }

    val volver = {
        val correo = form.correo
        viewModel.reiniciar()
        onVolver(correo)
    }

    ContenidoCentrado(modifier, anchoMaximo = 520.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Recuperar contraseña", style = MaterialTheme.typography.headlineMedium)

            AnimatedContent(
                targetState = paso,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 4 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 4 })
                },
                label = "pasoRecuperacion"
            ) { pasoActual ->
                when (pasoActual) {
                    PasoRecuperacion.Correo -> PasoCorreo(viewModel)
                    PasoRecuperacion.Codigo -> PasoCodigo(viewModel)
                    PasoRecuperacion.Listo -> PasoListo(viewModel, onIrAlLogin = volver)
                }
            }

            if (paso != PasoRecuperacion.Listo) {
                TextButton(onClick = volver, modifier = Modifier.fillMaxWidth()) {
                    Text("Volver a iniciar sesión")
                }
            }
        }
    }
}

// ---------- Paso 1: correo ----------
@Composable
private fun PasoCorreo(viewModel: RecuperarClaveViewModel) {
    val form by viewModel.form.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val procesando by viewModel.procesando.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Escribe el correo de tu cuenta y te enviaremos un código de ${RecuperarClaveValidator.LARGO_CODIGO} dígitos.")

        CampoFormulario(
            value = form.correo,
            onValueChange = viewModel::actualizarCorreo,
            label = "Correo electrónico",
            error = errores.correo,
            icono = Icons.Default.Email,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            ),
            onPerdioFoco = { viewModel.tocar(CampoRecuperar.Correo) }
        )

        ErrorAnimado(error)

        BotonPrincipal(
            texto = "Enviar código",
            procesando = procesando,
            onClick = viewModel::solicitarCodigo
        )
    }
}

// ---------- Paso 2: codigo y contrasena nueva ----------
@Composable
private fun PasoCodigo(viewModel: RecuperarClaveViewModel) {
    val form by viewModel.form.collectAsState()
    val errores by viewModel.errores.collectAsState()
    val procesando by viewModel.procesando.collectAsState()
    val error by viewModel.error.collectAsState()
    val aviso by viewModel.aviso.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        aviso?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Text(
            "Correo: ${form.correo.trim()}. El código vence en 10 minutos.",
            style = MaterialTheme.typography.bodySmall
        )

        CampoFormulario(
            value = form.codigo,
            onValueChange = viewModel::actualizarCodigo,
            label = "Código",
            error = errores.codigo,
            icono = Icons.Default.Lock,
            ayuda = "${form.codigo.length}/${RecuperarClaveValidator.LARGO_CODIGO} dígitos",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Next
            ),
            onPerdioFoco = { viewModel.tocar(CampoRecuperar.Codigo) }
        )
        CampoFormulario(
            value = form.nueva,
            onValueChange = viewModel::actualizarNueva,
            label = "Nueva contraseña",
            error = errores.nueva,
            icono = Icons.Default.Key,
            ayuda = "Mínimo ${RecuperarClaveValidator.CLAVE_MIN} caracteres",
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next
            ),
            onPerdioFoco = { viewModel.tocar(CampoRecuperar.Nueva) }
        )
        CampoFormulario(
            value = form.confirmacion,
            onValueChange = viewModel::actualizarConfirmacion,
            label = "Repite la nueva contraseña",
            error = errores.confirmacion,
            icono = Icons.Default.Lock,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            onPerdioFoco = { viewModel.tocar(CampoRecuperar.Confirmacion) }
        )

        ErrorAnimado(error)

        BotonPrincipal(
            texto = "Cambiar contraseña",
            procesando = procesando,
            onClick = viewModel::restablecer
        )
        TextButton(
            onClick = viewModel::volverAlCorreo,
            enabled = !procesando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿No te llegó? Pedir otro código")
        }
    }
}

// ---------- Listo ----------
@Composable
private fun PasoListo(viewModel: RecuperarClaveViewModel, onIrAlLogin: () -> Unit) {
    val aviso by viewModel.aviso.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Text(
            aviso ?: "Tu contraseña se cambió.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium
        )
        BotonPrincipal(texto = "Ir a iniciar sesión", procesando = false, onClick = onIrAlLogin)
    }
}

@Composable
private fun BotonPrincipal(texto: String, procesando: Boolean, onClick: () -> Unit) {
    val interaccion = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        enabled = !procesando,
        interactionSource = interaccion,
        modifier = Modifier
            .fillMaxWidth()
            .escalaAlPresionar(interaccion)
    ) {
        if (procesando) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text(texto)
        }
    }
}
