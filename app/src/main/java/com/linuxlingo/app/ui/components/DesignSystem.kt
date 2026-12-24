package com.linuxlingo.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.GreenSuccessDark
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxAccentDark
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxCardHigh
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleDark
import com.linuxlingo.app.ui.theme.LockedGray
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.RedHeartDark
import com.linuxlingo.app.ui.theme.TextOnAccent
import com.linuxlingo.app.ui.theme.TerminalBackground
import com.linuxlingo.app.ui.theme.TerminalPanel
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary

/** Cara, canto y contenido de una pieza táctil (botón, nodo de lección, ficha). */
enum class KeyTone(val face: Color, val edge: Color, val content: Color) {
    Primary(LinuxPurple, LinuxPurpleDark, Color.White),
    Accent(LinuxAccent, LinuxAccentDark, TextOnAccent),
    Success(GreenSuccess, GreenSuccessDark, Color(0xFF05291A)),
    Danger(RedHeart, RedHeartDark, Color(0xFF2B0808)),
    Neutral(LinuxCardHigh, LinuxBorder, TextPrimary),
    Disabled(LinuxCard, LinuxCard, LockedGray)
}

/** Botón con canto inferior que se hunde al pulsarlo, como una tecla. */
@Composable
fun KeyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: KeyTone = KeyTone.Primary,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val shown = if (enabled) tone else KeyTone.Disabled
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed && enabled) 4.dp else 0.dp, tween(70), label = "key")
    val radius = 16.dp

    Box(
        modifier
            .drawBehind {
                drawRoundRect(shown.edge, cornerRadius = CornerRadius(radius.toPx()))
            }
            .padding(bottom = 4.dp)
            .offset(y = sink)
            .clip(RoundedCornerShape(radius))
            .background(shown.face)
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.let {
                Icon(it, null, tint = shown.content, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = shown.content,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Superficie base de la app: un solo estilo de tarjeta para todas las pantallas. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    color: Color = LinuxCard,
    border: Color? = null,
    padding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val stroke = border?.let { BorderStroke(1.5.dp, it) }
    val body: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(padding), content = content)
    }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = shape, color = color, border = stroke, content = body)
    } else {
        Surface(modifier = modifier, shape = shape, color = color, border = stroke, content = body)
    }
}

@Composable
fun ProgressTrack(
    fraction: Float,
    modifier: Modifier = Modifier,
    color: Color = LinuxAccent,
    track: Color = LinuxCardHigh,
    height: Dp = 10.dp
) {
    val shown by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(600), label = "progress")
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(track)) {
        if (shown > 0f) {
            Box(Modifier.fillMaxWidth(shown.coerceAtLeast(0.03f)).fillMaxHeight().clip(CircleShape).background(color))
        }
    }
}

/** Icono sobre un cuadro redondeado teñido con su mismo color. */
@Composable
fun IconTile(icon: ImageVector, tint: Color, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.3f)).background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.54f))
    }
}

/** Etiqueta compacta con icono opcional. */
@Composable
fun Tag(text: String, color: Color, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier.clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.15f))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        icon?.let { Icon(it, null, tint = color, modifier = Modifier.size(14.dp)) }
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1)
    }
}

/** Ventana de terminal: una barra con el título y, debajo, contenido monoespaciado. */
@Composable
fun TerminalPane(
    modifier: Modifier = Modifier,
    title: String = "usuario@linux: ~",
    status: String? = null,
    statusColor: Color = GreenSuccess,
    border: Color = LinuxBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = TerminalBackground,
        border = BorderStroke(1.5.dp, border)
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().background(TerminalPanel).padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMono, color = TextSecondary)
                status?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, fontFamily = JetBrainsMono, color = statusColor)
                }
            }
            Column(Modifier.padding(14.dp), content = content)
        }
    }
}

/** El temario antepone emojis a algunos títulos; la interfaz ya aporta su propio icono. */
fun plainTitle(raw: String): String =
    raw.trimStart { !it.isLetterOrDigit() && it !in "¿¡/~.$-`'\"*<>|(" }.ifBlank { raw }
