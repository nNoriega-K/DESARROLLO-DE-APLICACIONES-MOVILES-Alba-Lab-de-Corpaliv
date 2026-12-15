package com.example.corpaliv.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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

private data class ContactoArea(val texto: String, val correo: String)

private data class AreaAlba(
    val titulo: String,
    val descripcion: String,
    @DrawableRes val foto: Int,
    val descripcionFoto: String,
    val contacto: ContactoArea? = null
)

private val AreasAlba = listOf(
    AreaAlba(
        titulo = "Taller de Emprendimiento",
        descripcion = "Nos enfocamos en la formación integral de personas, brindándoles habilidades sociales, " +
            "emocionales y laborales para que puedan integrarse con éxito al mundo laboral. A través de " +
            "diversas metodologías, fortalecemos su independencia, autonomía y competencias de empleabilidad. " +
            "También nos dedicamos al diseño, fabricación y producción de productos con valor y sentido, " +
            "fomentando la colaboración, el aprendizaje y el crecimiento mutuo.",
        foto = R.drawable.nosotros_taller,
        descripcionFoto = "Participantes trabajando con productos del taller",
        contacto = ContactoArea(
            texto = "Si quieres postular a nuestro taller, puedes contactar a Macarena Hasche:",
            correo = "mhasche@corpaliv.cl"
        )
    ),
    AreaAlba(
        titulo = "Intermediación Laboral",
        descripcion = "Brindamos mecanismos para promover y facilitar la inclusión laboral de personas con " +
            "discapacidad múltiple. Las acompañamos para que puedan integrarse al mundo laboral, " +
            "desarrollar sus habilidades y alcanzar su máximo potencial en sus entornos de trabajo.",
        foto = R.drawable.nosotros_intermediacion,
        descripcionFoto = "Participantes trabajando con computadores",
        contacto = ContactoArea(
            texto = "Si estás en búsqueda de empleo, postula con Carla Valdés:",
            correo = "cvaldes@corpaliv.cl"
        )
    ),
    AreaAlba(
        titulo = "Asesorías, capacitaciones y experiencias de vinculación",
        descripcion = "Desarrollamos asesorías, capacitaciones y actividades para empresas y organizaciones " +
            "que buscan incorporar conocimientos básicos de inclusión y discapacidad. Compartimos " +
            "experiencias de trabajo colaborativo desde el respeto y la empatía entre participantes " +
            "de Alba Lab y colaboradores de la empresa.",
        foto = R.drawable.nosotros_asesorias,
        descripcionFoto = "Actividad de capacitación de Alba Lab en una sala de reuniones"
    )
)

@Composable
fun NosotrosScreen(modifier: Modifier = Modifier) {
    ContenidoCentrado(
        modifier = modifier.background(MaterialTheme.colorScheme.surface),
        anchoMaximo = 1120.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            EncabezadoNosotros()
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 840.dp) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AreasAlba.forEach { area ->
                            FichaAreaAlba(area, Modifier.weight(1f), proporcionFoto = 1f)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        AreasAlba.forEach { area ->
                            FichaAreaAlba(area, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncabezadoNosotros() {
    Column(
        modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(Modifier.size(width = 126.dp, height = 63.dp).clipToBounds()) {
            drawCircle(
                color = AmarilloAlba,
                radius = size.width / 2f,
                center = Offset(size.width / 2f, 0f)
            )
            repeat(5) { fila ->
                val puntos = 9 - fila * 2
                repeat(puntos) { punto ->
                    drawCircle(
                        color = Color.White,
                        radius = 1.35.dp.toPx(),
                        center = Offset(
                            size.width / 2f + (punto - (puntos - 1) / 2f) * 5.dp.toPx(),
                            (6 + fila * 7).dp.toPx()
                        )
                    )
                }
            }
        }
        Text(
            text = "Qué hacemos",
            modifier = Modifier.semantics { heading() },
            color = if (isSystemInDarkTheme()) Color(0xFFFFA064) else NaranjaAlba,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Ofrecemos una variedad de experiencias y servicios que garantizan el conocimiento, " +
                "la exploración y el asesoramiento para promover la inclusión laboral.",
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun FichaAreaAlba(
    area: AreaAlba,
    modifier: Modifier = Modifier,
    proporcionFoto: Float = 1.45f
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Image(
            painter = painterResource(area.foto),
            contentDescription = area.descripcionFoto,
            modifier = Modifier.fillMaxWidth().aspectRatio(proporcionFoto),
            alignment = Alignment.TopCenter,
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = area.titulo,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            PuntosAlba(4)
            Text(area.descripcion, style = MaterialTheme.typography.bodyMedium)
            area.contacto?.let { ContactoAreaAlba(it) }
        }
    }
}

@Composable
private fun ContactoAreaAlba(contacto: ContactoArea) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BeigeAlba,
        contentColor = TextoSobreBeigeAlba,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = contacto.texto,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall
            )
            SelectionContainer {
                Text(
                    text = contacto.correo,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
