package com.example.corpaliv.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.corpaliv.R
import com.example.corpaliv.ui.components.AmarilloAlba
import com.example.corpaliv.ui.components.BeigeAlba
import com.example.corpaliv.ui.components.ContenidoCentrado
import com.example.corpaliv.ui.components.NaranjaAlba
import com.example.corpaliv.ui.components.PuntosAlba
import com.example.corpaliv.ui.components.TextoSobreBeigeAlba
import kotlinx.coroutines.launch

private val Servicios = listOf(
    "Capacitaciones en inclusión y discapacidad",
    "Experiencias de concientización",
    "Análisis de puesto de trabajo",
    "Elaboración de políticas de inclusión laboral",
    "Acompañamiento de inserción laboral",
    "Evaluación de accesibilidad universal",
    "Políticas de inclusión",
    "Hunting inclusivo"
)

private data class Organizacion(
    @DrawableRes val logo: Int,
    val nombre: String
)

private val GruposOrganizaciones = listOf(
    listOf(
        Organizacion(R.drawable.inicio_aliado_camara, "Cámara de Diputadas y Diputados de Chile"),
        Organizacion(R.drawable.inicio_aliado_andes, "Universidad de los Andes"),
        Organizacion(R.drawable.inicio_aliado_san_sebastian, "Universidad San Sebastián"),
        Organizacion(R.drawable.inicio_aliado_duoc, "Duoc UC"),
        Organizacion(R.drawable.inicio_aliado_makerspace, "Santiago MakerSpace"),
        Organizacion(R.drawable.inicio_aliado_krossbar, "Krossbar")
    ),
    listOf(
        Organizacion(R.drawable.inicio_aliado_colloky, "Colloky"),
        Organizacion(R.drawable.inicio_aliado_superzoo, "SuperZoo"),
        Organizacion(R.drawable.inicio_aliado_colbun, "Colbún"),
        Organizacion(R.drawable.inicio_aliado_autofact, "Autofact"),
        Organizacion(R.drawable.inicio_aliado_wood, "Wood"),
        Organizacion(R.drawable.inicio_aliado_zanartu, "Zañartu")
    ),
    listOf(
        Organizacion(R.drawable.inicio_aliado_louis_berger, "Louis Berger"),
        Organizacion(R.drawable.inicio_aliado_netnow, "Net Now"),
        Organizacion(R.drawable.inicio_aliado_taller, "Taller.1 Cowork"),
        Organizacion(R.drawable.inicio_aliado_cerrobayo, "Cerrobayo"),
        Organizacion(R.drawable.inicio_aliado_golder, "Golder"),
        Organizacion(R.drawable.inicio_aliado_cdz, "CDZ Minería")
    ),
    listOf(
        Organizacion(R.drawable.inicio_aliado_repuesto_center, "Repuesto Center"),
        Organizacion(R.drawable.inicio_aliado_fluor, "Fluor"),
        Organizacion(R.drawable.inicio_aliado_bigift, "B! Gift"),
        Organizacion(R.drawable.inicio_aliado_talent_one, "Talent-One"),
        Organizacion(R.drawable.inicio_aliado_wsp, "WSP"),
        Organizacion(R.drawable.inicio_aliado_primus_capital, "Primus Capital")
    )
)

@Composable
fun InicioScreen(onVerServicios: () -> Unit, modifier: Modifier = Modifier) {
    ContenidoCentrado(
        modifier = modifier.background(MaterialTheme.colorScheme.surface),
        anchoMaximo = 1120.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 740.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PanelServicios(
                            onVerServicios = onVerServicios,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(18.dp))
                        ) {
                            FotoServicios(Modifier.matchParentSize())
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        PanelServicios(onVerServicios = onVerServicios)
                        FotoServicios(
                            Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.35f)
                                .clip(RoundedCornerShape(18.dp))
                        )
                    }
                }
            }
            OrganizacionesInicio()
        }
    }
}

@Composable
private fun PanelServicios(onVerServicios: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = NaranjaAlba,
        contentColor = Color.White,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Experiencias y servicios para promover la inclusión laboral",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            PuntosAlba(4)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Servicios.forEach { servicio ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "›",
                            color = AmarilloAlba,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = servicio,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            TextButton(
                onClick = onVerServicios,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
            ) {
                Text("Ver todo", fontWeight = FontWeight.SemiBold)
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.padding(start = 4.dp).size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FotoServicios(modifier: Modifier) {
    Image(
        painter = painterResource(R.drawable.inicio_servicios),
        contentDescription = "Participante de Alba Lab mostrando un difusor colgante",
        modifier = modifier,
        alignment = Alignment.TopCenter,
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun OrganizacionesInicio() {
    val estado = rememberPagerState(pageCount = { GruposOrganizaciones.size })
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BeigeAlba,
        contentColor = TextoSobreBeigeAlba,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Han confiado en nosotros",
                modifier = Modifier.semantics { heading() },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineSmall
            )
            PuntosAlba(3)
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columnas = if (maxWidth >= 660.dp) 6 else 3
                HorizontalPager(
                    state = estado,
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    pageSpacing = 12.dp
                ) { pagina ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        GruposOrganizaciones[pagina].chunked(columnas).forEach { fila ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                fila.forEach { organizacion ->
                                    Image(
                                        painter = painterResource(organizacion.logo),
                                        contentDescription = organizacion.nombre,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    enabled = estado.currentPage > 0,
                    onClick = {
                        val anterior = (estado.currentPage - 1).coerceAtLeast(0)
                        scope.launch { estado.animateScrollToPage(anterior) }
                    }
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Grupo anterior de organizaciones"
                    )
                }
                val numeroGrupo = estado.currentPage + 1
                val cantidadGrupos = GruposOrganizaciones.size
                Row(
                    modifier = Modifier.semantics {
                        contentDescription = "Grupo $numeroGrupo de $cantidadGrupos"
                    },
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(cantidadGrupos) { indice ->
                        Box(
                            Modifier.size(7.dp).background(
                                if (indice == estado.currentPage) NaranjaAlba else Color(0xFFB5A99E),
                                CircleShape
                            )
                        )
                    }
                }
                IconButton(
                    enabled = estado.currentPage < GruposOrganizaciones.lastIndex,
                    onClick = {
                        val siguiente = (estado.currentPage + 1).coerceAtMost(GruposOrganizaciones.lastIndex)
                        scope.launch { estado.animateScrollToPage(siguiente) }
                    }
                ) {
                    Icon(
                        Icons.Default.KeyboardArrowRight,
                        contentDescription = "Siguiente grupo de organizaciones"
                    )
                }
            }
        }
    }
}
