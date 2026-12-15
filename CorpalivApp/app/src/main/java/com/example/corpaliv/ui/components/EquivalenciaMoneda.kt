package com.example.corpaliv.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.corpaliv.data.remote.TipoCambioConfig
import com.example.corpaliv.util.Conversor
import com.example.corpaliv.util.formatoFechaUtc
import com.example.corpaliv.util.formatoPesos
import com.example.corpaliv.viewmodel.EstadoCarga
import com.example.corpaliv.viewmodel.TipoCambioViewModel

// Muestra un monto en pesos tambien en dolares y euros, con la API externa de tipo de cambio.
// Ejemplo: "≈ US$5,30 · €4,60" y debajo "Tasas por ExchangeRate-API · 21/11/2026" (atribucion obligatoria).
// Si no hay monto no muestra nada; si la API falla, muestra un aviso corto con "Reintentar".
@Composable
fun EquivalenciaMoneda(
    montoClp: Int?,
    modifier: Modifier = Modifier,
    viewModel: TipoCambioViewModel = viewModel()
) {
    if (montoClp == null || montoClp <= 0) return
    val estado by viewModel.estado.collectAsState()

    when (val e = estado) {
        EstadoCarga.Cargando -> Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
            Text("Consultando tipo de cambio...", style = MaterialTheme.typography.bodySmall)
        }

        is EstadoCarga.Error -> Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                e.mensaje,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f, fill = false)
            )
            TextButton(onClick = { viewModel.cargar(forzar = true) }) { Text("Reintentar") }
        }

        is EstadoCarga.Listo -> {
            val tasas = e.datos
            val usd = Conversor.dolares(Conversor.convertir(montoClp, tasas.usd))
            val eur = Conversor.euros(Conversor.convertir(montoClp, tasas.eur))
            val abrirLink = LocalUriHandler.current

            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.semantics {
                        contentDescription = "${formatoPesos(montoClp)} equivalen a aproximadamente $usd o $eur"
                    }
                ) {
                    Icon(
                        Icons.Default.CurrencyExchange,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("≈ $usd · $eur", style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = buildString {
                        append("Tasas por ExchangeRate-API")
                        if (tasas.actualizado > 0) append(" · ${formatoFechaUtc(tasas.actualizado)}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { abrirLink.openUri(TipoCambioConfig.URL_ATRIBUCION) }
                )
            }
        }
    }
}
