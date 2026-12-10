package com.example.atmosalert.ui.components

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.atmosalert.ui.theme.AtmosTealDark
import com.example.atmosalert.ui.theme.AtmosTealPrimary

private val GlowColor = Color(0xFF5A9CA8)

/**
 * Fondo azul petróleo con degradado vertical y halos de luz difuminados
 * (arriba a la derecha y a la izquierda en el centro).
 */
fun Modifier.atmosGlowBackground(): Modifier = this
    .background(
        Brush.verticalGradient(
            colors = listOf(AtmosTealDark, AtmosTealPrimary, AtmosTealDark),
        ),
    )
    .drawBehind {
        drawGlow(
            center = Offset(size.width * 0.95f, size.height * 0.07f),
            radius = size.width * 0.65f,
            alpha = 0.30f,
        )
        drawGlow(
            center = Offset(size.width * 0.05f, size.height * 0.48f),
            radius = size.width * 0.6f,
            alpha = 0.26f,
        )
    }

private fun DrawScope.drawGlow(center: Offset, radius: Float, alpha: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(GlowColor.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}
