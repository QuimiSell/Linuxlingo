package com.linuxlingo.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxAccentDark
import com.linuxlingo.app.ui.theme.LinuxPurple

enum class TuxMood { Neutral, Happy, Celebrating, Sad }

private val TuxCoat = Color(0xFF453A78)
private val TuxCoatShade = Color(0xFF362D61)
private val TuxBelly = Color(0xFFF6F3FF)
private val TuxInk = Color(0xFF1C1733)

/** Mascota de la app. Se dibuja en un lienzo lógico de 100 x 110. */
@Composable
fun Tux(width: Dp, modifier: Modifier = Modifier, mood: TuxMood = TuxMood.Neutral) {
    Canvas(modifier.width(width).aspectRatio(100f / 110f)) {
        scale(size.width / 100f, pivot = Offset.Zero) { drawTux(mood) }
    }
}

private fun DrawScope.oval(color: Color, cx: Float, cy: Float, w: Float, h: Float) =
    drawOval(color, topLeft = Offset(cx - w / 2, cy - h / 2), size = Size(w, h))

private fun DrawScope.drawTux(mood: TuxMood) {
    // Patas
    oval(LinuxAccentDark, 35f, 102f, 27f, 12f)
    oval(LinuxAccentDark, 65f, 102f, 27f, 12f)
    oval(LinuxAccent, 35f, 100.5f, 27f, 11f)
    oval(LinuxAccent, 65f, 100.5f, 27f, 11f)

    // Aletas
    val wingAngle = when (mood) {
        TuxMood.Celebrating -> 125f
        TuxMood.Happy -> 28f
        TuxMood.Neutral -> 8f
        TuxMood.Sad -> -4f
    }
    val leftWing = Path().apply {
        moveTo(22f, 46f); cubicTo(12f, 56f, 6f, 70f, 9f, 84f)
        cubicTo(18f, 82f, 26f, 72f, 28f, 58f); close()
    }
    rotate(wingAngle, pivot = Offset(23f, 52f)) { drawPath(leftWing, TuxCoatShade) }
    scale(-1f, 1f, pivot = Offset(50f, 0f)) {
        rotate(wingAngle, pivot = Offset(23f, 52f)) { drawPath(leftWing, TuxCoatShade) }
    }

    // Cuerpo
    drawPath(
        Path().apply {
            moveTo(50f, 4f)
            cubicTo(70f, 4f, 78f, 20f, 78f, 38f)
            cubicTo(84f, 50f, 89f, 66f, 86f, 80f)
            cubicTo(83f, 96f, 67f, 101f, 50f, 101f)
            cubicTo(33f, 101f, 17f, 96f, 14f, 80f)
            cubicTo(11f, 66f, 16f, 50f, 22f, 38f)
            cubicTo(22f, 20f, 30f, 4f, 50f, 4f); close()
        },
        TuxCoat
    )

    // Barriga y cara
    drawPath(
        Path().apply {
            moveTo(50f, 44f)
            cubicTo(66f, 44f, 76f, 60f, 76f, 75f)
            cubicTo(76f, 90f, 64f, 95f, 50f, 95f)
            cubicTo(36f, 95f, 24f, 90f, 24f, 75f)
            cubicTo(24f, 60f, 34f, 44f, 50f, 44f); close()
        },
        TuxBelly
    )
    oval(TuxBelly, 40f, 32f, 21f, 25f)
    oval(TuxBelly, 60f, 32f, 21f, 25f)

    // Ojos
    val line = Stroke(width = 3.2f, cap = StrokeCap.Round)
    listOf(42f, 58f).forEach { x ->
        when (mood) {
            TuxMood.Happy, TuxMood.Celebrating -> drawArc(
                TuxInk, 200f, 140f, false, Offset(x - 4.5f, 28f), Size(9f, 9f), style = line
            )
            else -> {
                oval(TuxInk, x, 31f, 8f, 9.5f)
                oval(Color.White, x + 1.3f, 29f, 2.6f, 2.6f)
            }
        }
    }
    if (mood == TuxMood.Sad) {
        drawLine(TuxInk, Offset(35f, 23f), Offset(43f, 20f), 2.6f, StrokeCap.Round)
        drawLine(TuxInk, Offset(65f, 23f), Offset(57f, 20f), 2.6f, StrokeCap.Round)
    }

    // Pico
    drawPath(
        Path().apply { moveTo(39f, 42f); quadraticBezierTo(50f, 58f, 61f, 42f); close() },
        LinuxAccentDark
    )
    drawPath(
        Path().apply {
            moveTo(39f, 42f); quadraticBezierTo(50f, 32f, 61f, 42f)
            quadraticBezierTo(50f, 50f, 39f, 42f); close()
        },
        LinuxAccent
    )

    // Prompt ">_" en la barriga
    val prompt = Stroke(width = 4f, cap = StrokeCap.Round)
    drawPath(
        Path().apply { moveTo(39f, 67f); lineTo(46.5f, 73.5f); lineTo(39f, 80f) },
        LinuxPurple, style = prompt
    )
    drawLine(LinuxPurple, Offset(51f, 80f), Offset(61f, 80f), 4f, StrokeCap.Round)
}
