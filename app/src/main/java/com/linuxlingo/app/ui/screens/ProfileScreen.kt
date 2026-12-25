package com.linuxlingo.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.Achievements
import com.linuxlingo.app.data.CourseData
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.ui.components.IconTile
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.components.ProgressTrack
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.Tag
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.components.achievementIcon
import com.linuxlingo.app.ui.components.levelIcon
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleGlow
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.LockedGray
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

@Composable
fun ProfileScreen(
    progress: UserProgress,
    onResetProgress: () -> Unit,
    onExportProgress: () -> String,
    onImportProgress: (String, (Boolean) -> Unit) -> Unit,
    onUpdateUsername: (String) -> Unit = {},
    onToggleUnlockLevels: (Boolean) -> Unit = {},
    onToggleUnlockLessons: (Boolean) -> Unit = {},
    onDevCompleteLevel: (String) -> Unit = {},
    onDevResetToSequential: () -> Unit = {},
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var importMessage by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showEditUsernameDialog by remember { mutableStateOf(false) }
    var tempUsername by remember(progress.username) { mutableStateOf(progress.username) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(onExportProgress().toByteArray())
                }
                importMessage = "Progreso exportado correctamente"
            } catch (_: Exception) {
                importMessage = "Error al exportar"
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: ""
                onImportProgress(json) { ok ->
                    importMessage = if (ok) "Progreso importado correctamente" else "Archivo inválido"
                }
            } catch (_: Exception) {
                importMessage = "Error al importar"
            }
        }
    }

    val editUsername = {
        tempUsername = progress.username
        showEditUsernameDialog = true
    }

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = windowInfo.horizontalPadding, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ProfileHeader(progress, onEdit = editUsername)
            StatsRow(progress)

            if (windowInfo.isTabletLandscape) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LevelsOverviewCard(progress, Modifier.weight(1f))
                    AchievementsCard(progress, Modifier.weight(1f))
                }
            } else {
                LevelsOverviewCard(progress)
                AchievementsCard(progress)
            }

            if (progress.isOwnerTokenActive) {
                CreatorControlPanelCard(
                    progress = progress,
                    onToggleUnlockLevels = onToggleUnlockLevels,
                    onToggleUnlockLessons = onToggleUnlockLessons,
                    onDevCompleteLevel = onDevCompleteLevel,
                    onResetToSequential = onDevResetToSequential
                )
            }

            AccountCard(
                message = importMessage,
                onEditUsername = editUsername,
                onExport = { exportLauncher.launch("linuxsellq_backup.json") },
                onImport = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                onReset = { showResetDialog = true }
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("¿Borrar todo tu progreso?") },
            text = { Text("Perderás XP, racha, logros y lecciones completadas. No se puede deshacer, salvo que hayas exportado una copia. Tus lecciones para grabar se conservan.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedHeart, contentColor = KeyTone.Danger.content)
                ) { Text("Borrar progreso") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancelar", color = TextPrimary) }
            }
        )
    }
    if (showEditUsernameDialog) {
        AlertDialog(
            onDismissRequest = { showEditUsernameDialog = false },
            title = {
                Text(
                    text = if (progress.isOwnerTokenActive) "Identidad de creador" else "Nombre de usuario",
                    fontWeight = FontWeight.Bold,
                    color = if (progress.isOwnerTokenActive) LinuxAccent else Color.White
                )
            },
            text = {
                Column {
                    Text(
                        text = "Así aparecerás en tu perfil.",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = tempUsername,
                        onValueChange = { tempUsername = it.take(ProgressRepository.MAX_USERNAME_LENGTH) },
                        singleLine = true,
                        placeholder = { Text("Ej. TuxExplorer") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (ProgressRepository.isOwner(tempUsername)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Acceso de creador reconocido: vidas infinitas y panel desbloqueados.",
                            color = LinuxAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateUsername(tempUsername)
                        showEditUsernameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LinuxPurple)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditUsernameDialog = false }) {
                    Text("Cancelar", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AccountCard(
    message: String?,
    onEditUsername: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onReset: () -> Unit
) {
    Panel(Modifier.fillMaxWidth(), padding = 8.dp) {
        ActionRow(Icons.Default.Edit, "Cambiar nombre", onEditUsername)
        ActionRow(Icons.Default.FileUpload, "Exportar progreso", onExport)
        ActionRow(Icons.Default.FileDownload, "Importar progreso", onImport)
        ActionRow(Icons.Default.DeleteOutline, "Borrar progreso", onReset, RedHeart)
        message?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyMedium,
                color = LinuxPurpleLight,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun ActionRow(icon: ImageVector, text: String, onClick: () -> Unit, color: Color = TextPrimary) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (color == TextPrimary) TextSecondary else color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun ProfileHeader(progress: UserProgress, onEdit: () -> Unit) {
    val xpInLevel = progress.xp % ProgressRepository.XP_PER_LEVEL
    Panel(Modifier.fillMaxWidth(), color = LinuxPurpleGlow, padding = 20.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Tux(width = 84.dp, mood = TuxMood.Happy)
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Row(
                    Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClickLabel = "Cambiar nombre", onClick = onEdit)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        progress.username,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.Edit, null, tint = LinuxPurpleLight, modifier = Modifier.size(18.dp))
                }
                if (progress.isOwnerTokenActive) {
                    Spacer(Modifier.height(4.dp))
                    Tag("Creador · vidas infinitas", LinuxAccent, icon = Icons.Default.WorkspacePremium)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Nivel ${progress.level}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(
                "${ProgressRepository.XP_PER_LEVEL - xpInLevel} XP para el ${progress.level + 1}",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary.copy(alpha = 0.75f)
            )
        }
        Spacer(Modifier.height(8.dp))
        ProgressTrack(xpInLevel.toFloat() / ProgressRepository.XP_PER_LEVEL, track = Color(0xFF3C3268))
    }
}

@Composable
private fun StatsRow(progress: UserProgress) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard(Icons.Default.Bolt, "${progress.xp}", "XP total", BlueXp, Modifier.weight(1f))
        StatCard(Icons.Default.LocalFireDepartment, "${progress.activeStreak}", if (progress.activeStreak == 1) "Día seguido" else "Días seguidos", OrangeStreak, Modifier.weight(1f))
        StatCard(Icons.Default.TaskAlt, "${progress.completedLessons.size}", "Lecciones", GreenSuccess, Modifier.weight(1f))
    }
}

@Composable
private fun AchievementsCard(progress: UserProgress, modifier: Modifier = Modifier) {
    var showAll by rememberSaveable { mutableStateOf(false) }
    // Primero los conseguidos; el resto se pliega para no enterrar la cuenta bajo 22 filas
    val sorted = remember(progress.achievements) { Achievements.all.sortedBy { it.id !in progress.achievements } }
    val shown = if (showAll) sorted else sorted.take(4)

    Panel(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Logros", style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
            Text(
                "${progress.achievements.size}/${Achievements.all.size}",
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMono,
                color = LinuxAccent
            )
        }
        shown.forEach { achievement ->
            val unlocked = achievement.id in progress.achievements
            Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                IconTile(achievementIcon(achievement.id), if (unlocked) LinuxAccent else LockedGray)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(achievement.title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) TextPrimary else TextSecondary)
                    Text(achievement.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                if (unlocked) Icon(Icons.Default.Check, "Conseguido", tint = GreenSuccess, modifier = Modifier.size(20.dp))
                else Text("+${achievement.xpBonus} XP", style = MaterialTheme.typography.labelMedium, color = LockedGray)
            }
        }
        Spacer(Modifier.height(16.dp))
        KeyButton(
            if (showAll) "Ver menos" else "Ver todos los logros",
            { showAll = !showAll }, Modifier.fillMaxWidth(), tone = KeyTone.Neutral
        )
    }
}

@Composable
private fun LevelsOverviewCard(progress: UserProgress, modifier: Modifier = Modifier) {
    Panel(modifier.fillMaxWidth()) {
        Text("Tu recorrido", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        CourseData.levels.forEach { level ->
            val total = level.allLessons.size
            val done = level.allLessons.count { it.id in progress.completedLessons }
            val unlocked = level.id in progress.unlockedLevels || progress.devUnlockAllLevels
            val complete = total > 0 && done == total
            Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (unlocked) levelIcon(level.id) else Icons.Default.Lock, null,
                    tint = if (complete) GreenSuccess else if (unlocked) LinuxPurpleLight else LockedGray,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row {
                        Text(level.title, style = MaterialTheme.typography.titleSmall, color = if (unlocked) TextPrimary else TextSecondary, modifier = Modifier.weight(1f))
                        Text(
                            if (level.id == CourseData.LEVEL_MASTER && !unlocked) "Próximamente" else "$done/$total",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (unlocked) {
                        Spacer(Modifier.height(6.dp))
                        ProgressTrack(done.toFloat() / total.coerceAtLeast(1), color = if (complete) GreenSuccess else LinuxAccent, height = 6.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(icon: ImageVector, value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Panel(modifier, padding = 14.dp) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, maxLines = 1)
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
    }
}

@Composable
private fun CreatorControlPanelCard(
    progress: UserProgress,
    onToggleUnlockLevels: (Boolean) -> Unit,
    onToggleUnlockLessons: (Boolean) -> Unit,
    onDevCompleteLevel: (String) -> Unit,
    onResetToSequential: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LinuxCard),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, LinuxAccent.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(
                        text = "Panel de creador",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = LinuxAccent
                    )
                    Text(
                        text = "Solo tú ves este panel",
                        fontSize = 12.sp,
                        color = LinuxAccent.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Switch 1: Modo Grabación
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Modo grabación",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Entra a cualquier lección directamente sin bloqueo secuencial",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = progress.devUnlockAllLessons,
                    onCheckedChange = onToggleUnlockLessons,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LinuxAccent,
                        checkedTrackColor = LinuxPurple
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Switch 2: Desbloquear Todos los Niveles
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Desbloquear todos los niveles",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = Color.White
                    )
                    Text(
                        text = "Habilita Intermedio, Avanzado, Experto y Maestría en la Home",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = progress.devUnlockAllLevels,
                    onCheckedChange = onToggleUnlockLevels,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = LinuxAccent,
                        checkedTrackColor = LinuxPurple
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Completar un nivel al instante",
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CourseData.levels.forEach { lvl ->
                    val isDone = CourseData.isLevelComplete(lvl.id, progress.completedLessons)
                    OutlinedButton(
                        onClick = { onDevCompleteLevel(lvl.id) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isDone) LinuxPurple.copy(alpha = 0.35f) else Color.Transparent
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isDone) LinuxAccent else LinuxPurple
                        )
                    ) {
                        Text(
                            text = lvl.title + if (isDone) " ✓" else "",
                            fontSize = 11.sp,
                            color = if (isDone) LinuxAccent else Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = onResetToSequential,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF6B7280))
            ) {
                Text("Restablecer a modo alumno", fontSize = 12.sp, color = Color.White)
            }
        }
    }
}
