package com.linuxlingo.app.ui.screens

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.DailyIncident
import com.linuxlingo.app.data.DailyIncidents
import com.linuxlingo.app.data.IncidentRank
import com.linuxlingo.app.data.IncidentReport
import com.linuxlingo.app.data.IncidentVitals
import com.linuxlingo.app.data.ServiceState
import com.linuxlingo.app.ui.components.IconTile
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.components.ProgressTrack
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalThemeType

/** Entrada al incidente de hoy, encima de las misiones fijas. */
@Composable
fun DailyIncidentCard(
    incident: DailyIncident,
    solvedRank: String?,
    isActive: Boolean,
    theme: TerminalThemeType,
    onStart: () -> Unit,
    onResume: () -> Unit
) {
    val accent = if (solvedRank != null) GreenSuccess else RedHeart
    Panel(Modifier.fillMaxWidth(), color = theme.cardBackground, border = accent) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Tux(width = 56.dp, mood = if (solvedRank != null) TuxMood.Happy else TuxMood.Sad)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (solvedRank != null) "Incidente de hoy · resuelto con rango $solvedRank" else "Incidente de hoy · hasta +${IncidentRank.S.xp} XP",
                    style = MaterialTheme.typography.labelMedium, color = accent
                )
                Text(incident.title, style = MaterialTheme.typography.titleMedium, color = theme.textColor)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(incident.symptom, style = MaterialTheme.typography.bodyMedium, color = theme.textColor.copy(alpha = 0.85f))
        Spacer(Modifier.height(16.dp))
        KeyButton(
            text = when {
                isActive -> "Volver a la guardia"
                solvedRank != null -> "Repetir sin XP"
                else -> "Tomar la guardia"
            },
            onClick = if (isActive) onResume else onStart,
            modifier = Modifier.fillMaxWidth(),
            tone = if (solvedRank != null && !isActive) KeyTone.Neutral else KeyTone.Accent
        )
    }
}

/** Biblioteca de averías para grabar: la app teclea la solución mientras el autor narra. */
@Composable
fun RecordingCard(theme: TerminalThemeType, onRecord: (DailyIncident) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Panel(Modifier.fillMaxWidth(), color = theme.cardBackground) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(Icons.Default.Videocam, theme.accentColor)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Grabar una lección", style = MaterialTheme.typography.titleMedium, color = theme.textColor)
                Text(
                    "Toca la consola y la app teclea el siguiente comando. Tú solo narras.",
                    style = MaterialTheme.typography.bodySmall, color = theme.textColor.copy(alpha = 0.7f)
                )
            }
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            DailyIncidents.library.forEach { incident ->
                Column(Modifier.fillMaxWidth().clickable { onRecord(incident) }.padding(vertical = 10.dp)) {
                    Text(incident.topic, style = MaterialTheme.typography.bodyLarge, color = theme.textColor)
                    Text(
                        "${incident.title} · ${incident.solution.size} pasos",
                        style = MaterialTheme.typography.bodySmall, color = theme.textColor.copy(alpha = 0.7f)
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        KeyButton(
            text = if (expanded) "Ocultar lecciones" else "Elegir lección",
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth(),
            tone = KeyTone.Neutral
        )
    }
}

/** Panel en vivo del servidor: cambia con cada comando. */
@Composable
fun IncidentMonitor(
    title: String,
    service: String,
    vitals: IncidentVitals,
    compact: Boolean,
    theme: TerminalThemeType,
    onHint: () -> Unit,
    onClose: () -> Unit,
    onExit: () -> Unit,
    onRetake: (() -> Unit)? = null
) {
    Panel(Modifier.fillMaxWidth().padding(8.dp), color = theme.cardBackground, padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Tux(width = if (compact) 28.dp else 44.dp, mood = if (vitals.healthy) TuxMood.Happy else TuxMood.Sad)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                if (!compact) {
                    Text(title, fontWeight = FontWeight.Bold, color = theme.accentColor, fontSize = 15.sp)
                }
                ServiceLight(service, vitals.service, theme)
            }
            onRetake?.let {
                IconButton(onClick = it) { Icon(Icons.Default.Replay, "Repetir toma", tint = theme.textColor) }
            }
            TextButton(onClick = onExit) { Text("Salir", color = theme.textColor) }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Gauge("CPU", vitals.cpu, DailyIncidents.CPU_ALERT, theme, Modifier.weight(1f))
            Gauge("Disco", vitals.disk, DailyIncidents.DISK_ALERT, theme, Modifier.weight(1f))
        }
        // Con el teclado abierto se cede el espacio a la salida de la consola
        if (!compact && onRetake == null) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onHint,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textColor)
                ) {
                    Icon(Icons.Default.Lightbulb, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Pista", fontSize = 13.sp)
                }
                Button(
                    onClick = onClose,
                    modifier = Modifier.weight(1.5f),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.accentColor, contentColor = theme.onAccent)
                ) {
                    Icon(Icons.Default.CheckCircle, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Cerrar incidente", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ServiceLight(service: String, state: ServiceState, theme: TerminalThemeType) {
    val (label, target) = when (state) {
        ServiceState.UP -> "funcionando" to GreenSuccess
        ServiceState.SLOW -> "muy lento" to OrangeStreak
        ServiceState.DOWN -> "caído" to RedHeart
    }
    val color by animateColorAsState(target, label = "service")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(
            "$service: $label", fontSize = 13.sp, fontFamily = JetBrainsMono, color = theme.textColor,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Gauge(label: String, percent: Int, alert: Int, theme: TerminalThemeType, modifier: Modifier) {
    val color: Color by animateColorAsState(if (percent >= alert) RedHeart else GreenSuccess, label = label)
    Column(modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 12.sp, color = theme.textColor.copy(alpha = 0.8f))
            Text("$percent%", fontSize = 12.sp, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(4.dp))
        ProgressTrack(percent / 100f, color = color, track = theme.background, height = 6.dp)
    }
}

@Composable
fun IncidentHintDialog(hints: List<String>, used: Int, onNext: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pistas ($used de ${hints.size})", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (used == 0) Text("Cada pista baja tu puntuación. ¿Quieres ver la primera?", fontSize = 15.sp)
                hints.take(used).forEachIndexed { index, hint -> Text("${index + 1}. $hint", fontSize = 15.sp) }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Volver a la terminal") } },
        dismissButton = {
            if (used < hints.size) TextButton(onClick = onNext) { Text(if (used == 0) "Ver pista" else "Otra pista") }
        }
    )
}

@Composable
fun IncidentReportDialog(incident: DailyIncident, report: IncidentReport, xp: Int?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val rankColor = when (report.rank) {
        IncidentRank.S -> LinuxAccent
        IncidentRank.A -> GreenSuccess
        else -> OrangeStreak
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Servidor recuperado", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tux(width = 72.dp, mood = TuxMood.Celebrating)
                    Spacer(Modifier.width(20.dp))
                    Column {
                        Text("Rango", fontSize = 13.sp)
                        Text(report.rank.name, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = rankColor)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("${report.duration} · ${report.commands} comandos · ${report.hints} pistas", fontSize = 14.sp)
                if (report.collateral.isEmpty()) {
                    Text("Sin daños colaterales", fontSize = 14.sp, color = GreenSuccess)
                } else {
                    report.collateral.forEach { Text(it, fontSize = 14.sp, color = RedHeart) }
                }
                Spacer(Modifier.height(12.dp))
                Text("Qué pasó", fontWeight = FontWeight.SemiBold)
                Text(incident.explanation, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Text("Una forma de resolverlo", fontWeight = FontWeight.SemiBold)
                Text(incident.solution.joinToString("\n") { "$ $it" }, fontSize = 12.sp, fontFamily = JetBrainsMono)
                if (xp != null) Text(
                    if (xp > 0) "+$xp XP" else "Ya habías cobrado el XP de hoy",
                    modifier = Modifier.padding(top = 12.dp),
                    fontSize = if (xp > 0) 20.sp else 14.sp, fontWeight = FontWeight.Bold, color = GreenSuccess
                )
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Listo") } },
        dismissButton = {
            TextButton(onClick = {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, report.shareText())
                context.startActivity(Intent.createChooser(send, "Compartir resultado"))
            }) {
                Icon(Icons.Default.Share, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Compartir")
            }
        }
    )
}
