package com.example.corpaliv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val NaranjaAlba = Color(0xFFC15212)
internal val AmarilloAlba = Color(0xFFFFC400)
internal val BeigeAlba = Color(0xFFF7F0E7)
internal val TextoSobreBeigeAlba = Color(0xFF21170F)

@Composable
internal fun PuntosAlba(cantidad: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(cantidad) {
            Box(Modifier.size(7.dp).background(AmarilloAlba, CircleShape))
        }
    }
}
