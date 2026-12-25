package com.linuxlingo.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.linuxlingo.app.data.CustomLesson
import com.linuxlingo.app.data.DailyIncidents
import com.linuxlingo.app.data.TypingSpeed
import com.linuxlingo.app.data.plural
import com.linuxlingo.app.ui.components.IconTile
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalThemeType
import com.linuxlingo.app.viewmodel.RecordingTake

/** Lecciones para grabar, propias o de la biblioteca: la app teclea los comandos mientras el autor narra. */
@Composable
fun RecordingCard(
    theme: TerminalThemeType,
    lessons: List<CustomLesson>,
    speed: TypingSpeed,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onRecord: (RecordingTake) -> Unit,
    onSaveLesson: (CustomLesson) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onSpeedChange: (TypingSpeed) -> Unit
) {
    // Id de la lección en edición; vacío para una nueva
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf<CustomLesson?>(null) }

    Panel(Modifier.fillMaxWidth(), color = theme.cardBackground) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(Icons.Default.Videocam, theme.accentColor)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Grabar una lección", style = MaterialTheme.typography.titleMedium, color = theme.textColor)
                Text(
                    "Toca la consola y la app teclea el siguiente comando. Para salir, pulsa Atrás.",
                    style = MaterialTheme.typography.bodySmall, color = theme.textColor.copy(alpha = 0.7f)
                )
            }
        }
        if (expanded) {
            Spacer(Modifier.height(12.dp))
            SectionLabel("Velocidad de tecleo", theme)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TypingSpeed.entries.forEach {
                    FilterChip(
                        selected = it == speed,
                        onClick = { onSpeedChange(it) },
                        label = { Text(it.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            labelColor = theme.textColor,
                            selectedContainerColor = theme.accentColor,
                            selectedLabelColor = theme.onAccent
                        )
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            SectionLabel("Tus lecciones", theme)
            lessons.forEach { lesson ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LessonRow(lesson.title, plural(lesson.commands.size, "paso", "pasos"), theme, Modifier.weight(1f)) {
                        onRecord(RecordingTake(lesson))
                    }
                    IconButton(onClick = { editingId = lesson.id }) {
                        Icon(Icons.Default.Edit, "Editar ${lesson.title}", tint = theme.textColor.copy(alpha = 0.8f))
                    }
                    IconButton(onClick = { deleting = lesson }) {
                        Icon(Icons.Default.DeleteOutline, "Borrar ${lesson.title}", tint = theme.textColor.copy(alpha = 0.8f))
                    }
                }
            }
            TextButton(onClick = { editingId = "" }, colors = ButtonDefaults.textButtonColors(contentColor = theme.accentColor)) {
                Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nueva lección")
            }
            Spacer(Modifier.height(8.dp))
            SectionLabel("Averías listas para grabar", theme)
            DailyIncidents.library.forEach { incident ->
                LessonRow(
                    incident.topic, "${incident.title} · ${plural(incident.solution.size, "paso", "pasos")}", theme, Modifier.fillMaxWidth()
                ) { onRecord(RecordingTake(incident)) }
            }
        }
        Spacer(Modifier.height(12.dp))
        KeyButton(
            text = if (expanded) "Ocultar lecciones" else "Elegir lección",
            onClick = { onExpandedChange(!expanded) },
            modifier = Modifier.fillMaxWidth(),
            tone = KeyTone.Neutral
        )
    }

    editingId?.let { id ->
        LessonEditor(
            lesson = lessons.find { it.id == id },
            onSave = {
                onSaveLesson(it)
                editingId = null
            },
            onDismiss = { editingId = null }
        )
    }

    deleting?.let { lesson ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("¿Borrar esta lección?", fontWeight = FontWeight.Bold) },
            text = { Text("Se borrará \"${lesson.title}\" y no podrás recuperarla.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteLesson(lesson.id)
                        deleting = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedHeart, contentColor = KeyTone.Danger.content)
                ) { Text("Borrar lección") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SectionLabel(text: String, theme: TerminalThemeType) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = theme.accentColor)
}

@Composable
private fun LessonRow(title: String, detail: String, theme: TerminalThemeType, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.clickable(onClick = onClick).padding(vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = theme.textColor)
        Text(detail, style = MaterialTheme.typography.bodySmall, color = theme.textColor.copy(alpha = 0.7f))
    }
}

/** Crea una lección o edita [lesson]. */
@Composable
private fun LessonEditor(lesson: CustomLesson?, onSave: (CustomLesson) -> Unit, onDismiss: () -> Unit) {
    var title by rememberSaveable { mutableStateOf(lesson?.title.orEmpty()) }
    var script by rememberSaveable { mutableStateOf(lesson?.script.orEmpty()) }
    val edited = if (lesson == null) CustomLesson.of(title, script) else CustomLesson.of(title, script, lesson.id)
    val unknown = remember(script) { CustomLesson.unknownCommands(script) }
    val scripted = remember(script) { CustomLesson.scriptedPrograms(script) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (lesson == null) "Nueva lección" else "Editar lección", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.replace("\n", " ") },
                    label = { Text("Título") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = script,
                    onValueChange = { script = it },
                    label = { Text("Comandos, uno por línea") },
                    minLines = 4,
                    textStyle = TextStyle(fontFamily = JetBrainsMono, fontSize = 14.sp),
                    // Sin autocorrección: el teclado cambiaría 'ls' por otra palabra
                    keyboardOptions = KeyboardOptions(autoCorrect = false, keyboardType = KeyboardType.Ascii),
                    modifier = Modifier.fillMaxWidth()
                )
                if (unknown.isNotEmpty()) Text(
                    "La terminal simulada no conoce: ${unknown.joinToString(", ")}",
                    fontSize = 13.sp, color = OrangeStreak
                )
                if (scripted.isNotEmpty()) Text(
                    "Muestran una salida de ejemplo, no el resultado real: ${scripted.joinToString(", ")}",
                    fontSize = 13.sp, color = OrangeStreak
                )
            }
        },
        confirmButton = {
            Button(onClick = { edited?.let(onSave) }, enabled = edited != null) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

/** Línea de comandos de una toma. No es un campo de texto: así no abre el teclado y un comando largo se ve entero. */
@Composable
fun TakePrompt(
    command: String,
    theme: TerminalThemeType,
    onTap: () -> Unit,
    onRetake: () -> Unit,
    onExit: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.cardBackground)
            .clickable(remember { MutableInteractionSource() }, indication = null, onClick = onTap)
            .padding(start = 12.dp, end = 4.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = theme.promptColor, fontWeight = FontWeight.Bold)) { append("$ ") }
                append(command)
                withStyle(SpanStyle(color = theme.accentColor)) { append("█") }
            },
            color = theme.textColor,
            fontFamily = JetBrainsMono,
            fontSize = 18.sp,
            modifier = Modifier.weight(1f).padding(vertical = 10.dp)
        )
        // Apagados para no distraer en el vídeo
        val tint = theme.textColor.copy(alpha = 0.35f)
        IconButton(onClick = onRetake) { Icon(Icons.Default.Replay, "Repetir toma", Modifier.size(20.dp), tint = tint) }
        IconButton(onClick = onExit) { Icon(Icons.Default.Close, "Salir de la toma", Modifier.size(20.dp), tint = tint) }
    }
}

/** Durante una toma: sin barra de estado, con su reloj y sus avisos, y sin que la pantalla se apague al narrar. */
@Composable
fun CleanFrame() {
    val view = LocalView.current
    DisposableEffect(view) {
        val controller = (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.statusBars())
        view.keepScreenOn = true
        onDispose {
            controller?.show(WindowInsetsCompat.Type.statusBars())
            view.keepScreenOn = false
        }
    }
}
