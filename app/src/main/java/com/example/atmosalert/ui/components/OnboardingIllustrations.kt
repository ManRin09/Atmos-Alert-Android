package com.example.atmosalert.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.atmosalert.ui.screens.onboarding.OnboardingIllustration
import com.example.atmosalert.ui.theme.AtmosTealPrimary
import kotlin.math.cos
import kotlin.math.sin

private val IllustrationOutline = Color(0xFF0A2A35)
private val CloudWhite = Color(0xFFF1F3F8)
private val SunYellow = Color(0xFFFBBF24)
private val SunOrange = Color(0xFFF59E0B)
private val RainBlue = Color(0xFF9CCFE8)
private val PinTeal = Color(0xFF2A9DAF)
private val BadgeGray = Color(0xFFCBD5E1)
private val WindGray = Color(0xFFB8C7CE)

// Las ilustraciones se dibujan en un lienzo virtual de 200 x 160 unidades.
private const val VIEWPORT_WIDTH = 200f
private const val OUTLINE = 3.5f

@Composable
fun OnboardingHeroIllustration(
    illustration: OnboardingIllustration,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = 240.dp, height = 192.dp)) {
        val unit = size.width / VIEWPORT_WIDTH
        scale(scale = unit, pivot = Offset.Zero) {
            when (illustration) {
                OnboardingIllustration.FORECAST -> drawForecast()
                OnboardingIllustration.ALERTS -> drawAlerts()
                OnboardingIllustration.PLANNER -> drawPlanner()
            }
        }
    }
}

// Pantalla 1: nube con sol.
private fun DrawScope.drawForecast() {
    drawSun(center = Offset(125f, 55f), radius = 26f)
    drawCloud(offset = Offset(30f, 45f))
}

// Pantalla 2: nube de tormenta con rayo y gotas.
private fun DrawScope.drawAlerts() {
    drawCloud(offset = Offset(40f, 8f))

    listOf(
        Offset(72f, 112f),
        Offset(84f, 134f),
        Offset(128f, 112f),
        Offset(116f, 134f),
    ).forEach { drawDrop(it) }

    val bolt = Path().apply {
        moveTo(106f, 66f)
        lineTo(86f, 104f)
        lineTo(99f, 104f)
        lineTo(90f, 140f)
        lineTo(122f, 94f)
        lineTo(108f, 94f)
        lineTo(116f, 66f)
        close()
    }
    drawPath(bolt, SunYellow)
    drawPath(bolt, IllustrationOutline, style = Stroke(width = OUTLINE, join = StrokeJoin.Round))
}

// Pantalla 3: nube con lluvia, ubicación, viento y calendario.
private fun DrawScope.drawPlanner() {
    drawCloud(offset = Offset(18f, 22f))

    listOf(
        Offset(44f, 116f),
        Offset(60f, 112f),
        Offset(76f, 116f),
        Offset(52f, 130f),
        Offset(68f, 128f),
    ).forEach { start ->
        drawLine(
            color = WindGray,
            start = start,
            end = start + Offset(-3f, 7f),
            strokeWidth = 3f,
            cap = StrokeCap.Round,
        )
    }

    drawPin(center = Offset(130f, 40f), radius = 19f)

    drawLine(WindGray, Offset(156f, 56f), Offset(174f, 56f), strokeWidth = 3f, cap = StrokeCap.Round)
    drawLine(WindGray, Offset(160f, 64f), Offset(180f, 64f), strokeWidth = 3f, cap = StrokeCap.Round)

    drawCalendar(topLeft = Offset(98f, 82f), size = Size(60f, 56f))
    drawCheckBadge(center = Offset(156f, 136f), radius = 12f)
}

private fun DrawScope.drawCloud(offset: Offset) {
    val circles = listOf(
        Offset(30f, 50f) to 22f,
        Offset(62f, 35f) to 32f,
        Offset(95f, 52f) to 22f,
    )
    val rectTopLeft = offset + Offset(0f, 45f)
    val rectSize = Size(120f, 40f)
    val corner = 20f

    // Contorno: se dibuja la silueta algo más grande en color oscuro...
    circles.forEach { (c, r) -> drawCircle(IllustrationOutline, r + OUTLINE, offset + c) }
    drawRoundRect(
        color = IllustrationOutline,
        topLeft = rectTopLeft - Offset(OUTLINE, OUTLINE),
        size = Size(rectSize.width + OUTLINE * 2, rectSize.height + OUTLINE * 2),
        cornerRadius = CornerRadius(corner + OUTLINE),
    )
    // ...y encima el relleno blanco.
    circles.forEach { (c, r) -> drawCircle(CloudWhite, r, offset + c) }
    drawRoundRect(
        color = CloudWhite,
        topLeft = rectTopLeft,
        size = rectSize,
        cornerRadius = CornerRadius(corner),
    )
}

private fun DrawScope.drawSun(center: Offset, radius: Float) {
    listOf(-90f, -135f, -45f, 0f).forEach { degrees ->
        val rad = Math.toRadians(degrees.toDouble())
        val dir = Offset(cos(rad).toFloat(), sin(rad).toFloat())
        drawLine(
            color = SunYellow,
            start = center + dir * (radius + 9f),
            end = center + dir * (radius + 19f),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
        )
    }
    drawCircle(IllustrationOutline, radius + OUTLINE, center)
    drawCircle(SunOrange, radius, center)
    drawCircle(SunYellow, radius * 0.86f, center + Offset(-2.5f, -2.5f))
}

private fun DrawScope.drawDrop(center: Offset, radius: Float = 4f) {
    val drop = Path().apply {
        moveTo(center.x, center.y - radius * 2.25f)
        lineTo(center.x + radius * 0.92f, center.y - radius * 0.38f)
        arcTo(
            rect = Rect(center, radius),
            startAngleDegrees = -22f,
            sweepAngleDegrees = 224f,
            forceMoveTo = false,
        )
        close()
    }
    drawPath(drop, RainBlue)
}

private fun DrawScope.drawPin(center: Offset, radius: Float) {
    val tail = Path().apply {
        moveTo(center.x - radius * 0.9f, center.y + 7f)
        lineTo(center.x + radius * 0.9f, center.y + 7f)
        lineTo(center.x, center.y + radius * 2f)
        close()
    }
    drawPath(tail, IllustrationOutline, style = Stroke(width = OUTLINE * 2, join = StrokeJoin.Round))
    drawCircle(IllustrationOutline, radius + OUTLINE, center)
    drawPath(tail, PinTeal)
    drawCircle(PinTeal, radius, center)
    drawCircle(CloudWhite, 7f, center)
    drawCircle(IllustrationOutline, 7f, center, style = Stroke(width = 3f))
}

private fun DrawScope.drawCalendar(topLeft: Offset, size: Size) {
    val corner = 8f
    drawRoundRect(
        color = IllustrationOutline,
        topLeft = topLeft - Offset(OUTLINE, OUTLINE),
        size = Size(size.width + OUTLINE * 2, size.height + OUTLINE * 2),
        cornerRadius = CornerRadius(corner + OUTLINE),
    )
    drawRoundRect(CloudWhite, topLeft, size, CornerRadius(corner))

    val headerY = topLeft.y + 14f
    drawLine(
        color = IllustrationOutline,
        start = Offset(topLeft.x, headerY),
        end = Offset(topLeft.x + size.width, headerY),
        strokeWidth = 3f,
    )

    listOf(15f, 45f).forEach { x ->
        drawLine(
            color = IllustrationOutline,
            start = Offset(topLeft.x + x, topLeft.y - 6f),
            end = Offset(topLeft.x + x, topLeft.y + 6f),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
        )
    }

    val cell = 8f
    listOf(21f, 36f).forEach { row ->
        listOf(8f, 23f, 38f).forEach { col ->
            drawRoundRect(
                color = AtmosTealPrimary,
                topLeft = topLeft + Offset(col, row),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(2f),
            )
        }
    }
}

private fun DrawScope.drawCheckBadge(center: Offset, radius: Float) {
    drawCircle(IllustrationOutline, radius + OUTLINE, center)
    drawCircle(BadgeGray, radius, center)
    val check = Path().apply {
        moveTo(center.x - 6f, center.y)
        lineTo(center.x - 1.5f, center.y + 4.5f)
        lineTo(center.x + 6f, center.y - 4.5f)
    }
    drawPath(
        path = check,
        color = IllustrationOutline,
        style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
