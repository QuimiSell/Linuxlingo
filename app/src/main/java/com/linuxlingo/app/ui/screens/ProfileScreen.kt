package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.Achievements
import com.linuxlingo.app.data.CourseData
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.GreenDark
import com.linuxlingo.app.ui.theme.GreenPrimary
import com.linuxlingo.app.ui.theme.GreenSurface
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.PurpleLevel
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo
import com.linuxlingo.app.ui.util.WindowWidthClass

@Composable
fun ProfileScreen(
    progress: UserProgress,
    onResetProgress: () -> Unit,
    onExportProgress: () -> String,
    onImportProgress: (String, (Boolean) -> Unit) -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var importMessage by remember { mutableStateOf<String?>(null) }
    var showGoogleSoon by remember { mutableStateOf(false) }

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

    val totalLessons = CourseData.getAllLessons().size
    val completedCount = progress.completedLessons.size
    val xpToNextLevel = ProgressRepository.XP_PER_LEVEL - (progress.xp % ProgressRepository.XP_PER_LEVEL)
    val levelProgress = (progress.xp % ProgressRepository.XP_PER_LEVEL).toFloat() / ProgressRepository.XP_PER_LEVEL

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = windowInfo.horizontalPadding, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileHeader(progress, windowInfo)

            Spacer(modifier = Modifier.height(24.dp))

            if (windowInfo.widthClass == WindowWidthClass.Expanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        LevelProgressCard(progress, xpToNextLevel, levelProgress)
                        Spacer(modifier = Modifier.height(16.dp))
                        StatsGrid(progress, completedCount, totalLessons, twoColumns = true)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        AchievementsCard(progress)
                        Spacer(modifier = Modifier.height(16.dp))
                        LevelsOverviewCard(progress)
                    }
                }
            } else {
                LevelProgressCard(progress, xpToNextLevel, levelProgress)
                Spacer(modifier = Modifier.height(16.dp))
                StatsGrid(progress, completedCount, totalLessons, twoColumns = false)
                Spacer(modifier = Modifier.height(16.dp))
                AchievementsCard(progress)
                Spacer(modifier = Modifier.height(16.dp))
                LevelsOverviewCard(progress)
            }

            Spacer(modifier = Modifier.height(16.dp))
            AccountBackupCard(
                onExport = { exportLauncher.launch("linuxlingo_backup.json") },
                onImport = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                onGoogleSignIn = { showGoogleSoon = true }
            )

            importMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(msg, color = GreenDark, fontSize = 14.sp, textAlign = TextAlign.Center)
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onResetProgress,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Reiniciar progreso", color = RedHeart)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showGoogleSoon) {
        AlertDialog(
            onDismissRequest = { showGoogleSoon = false },
            title = { Text("Cuenta Google") },
            text = { Text("La sincronización con Google estará disponible próximamente. Mientras tanto, usa exportar/importar para respaldar tu progreso.") },
            confirmButton = {
                TextButton(onClick = { showGoogleSoon = false }) {
                    Text("Entendido", color = LinuxPurple)
                }
            }
        )
    }
}

@Composable
private fun AccountBackupCard(
    onExport: () -> Unit,
    onImport: () -> Unit,
    onGoogleSignIn: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LinuxCard),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("🔐 Cuenta y respaldo", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenDark)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onGoogleSignIn,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = LinuxPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Conectar con Google — Próximamente")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Exportar progreso (JSON)", color = GreenDark)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onImport,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Importar progreso", color = GreenDark)
            }
        }
    }
}

@Composable
private fun ProfileHeader(progress: UserProgress, windowInfo: WindowInfo) {
    val avatarSize = if (windowInfo.isTablet) 120.dp else 100.dp
    val emojiSize = if (windowInfo.isTablet) 56.sp else 48.sp

    Box(
        modifier = Modifier
            .size(avatarSize)
            .clip(CircleShape)
            .background(GreenPrimary),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "🐧", fontSize = emojiSize)
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "Linux Learner",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = GreenDark
    )

    Text(
        text = "Nivel ${progress.level}",
        fontSize = 16.sp,
        color = PurpleLevel,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun LevelProgressCard(
    progress: UserProgress,
    xpToNextLevel: Int,
    levelProgress: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LinuxCard),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Progreso al nivel ${progress.level + 1}", fontWeight = FontWeight.Medium)
                Text(text = "$xpToNextLevel XP restantes", color = TextSecondary, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { levelProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp),
                color = GreenPrimary,
                trackColor = GreenSurface
            )
        }
    }
}

@Composable
private fun StatsGrid(
    progress: UserProgress,
    completedCount: Int,
    totalLessons: Int,
    twoColumns: Boolean
) {
    val stats = listOf(
        Triple("⚡", "${progress.xp}", "XP Total") to BlueXp,
        Triple("🔥", "${progress.streak}", "Racha") to OrangeStreak,
        Triple("❤️", "${progress.hearts}/${ProgressRepository.MAX_HEARTS}", "Vidas") to RedHeart,
        Triple("📚", "$completedCount/$totalLessons", "Lecciones") to GreenDark
    )

    if (twoColumns) {
        stats.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { (stat, color) ->
                    StatCard(
                        modifier = Modifier.weight(1f),
                        emoji = stat.first,
                        value = stat.second,
                        label = stat.third,
                        color = color
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(Modifier.weight(1f), stats[0].first.first, stats[0].first.second, stats[0].first.third, stats[0].second)
            StatCard(Modifier.weight(1f), stats[1].first.first, stats[1].first.second, stats[1].first.third, stats[1].second)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(Modifier.weight(1f), stats[2].first.first, stats[2].first.second, stats[2].first.third, stats[2].second)
            StatCard(Modifier.weight(1f), stats[3].first.first, stats[3].first.second, stats[3].first.third, stats[3].second)
        }
    }
}

@Composable
private fun AchievementsCard(progress: UserProgress) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LinuxCard),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Logros (${progress.achievements.size}/${Achievements.all.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenDark)
            Spacer(modifier = Modifier.height(12.dp))
            Achievements.all.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { achievement ->
                        val unlocked = achievement.id in progress.achievements
                        Card(
                            modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (unlocked) GreenSurface else Color(0xFFF5F5F5)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (unlocked) achievement.emoji else "🔒", fontSize = 20.sp)
                                Text(
                                    achievement.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    color = if (unlocked) GreenDark else TextSecondary
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun LevelsOverviewCard(progress: UserProgress) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GreenSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Progreso por nivel", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenDark)
            Spacer(modifier = Modifier.height(12.dp))
            CourseData.levels.forEach { level ->
                val total = level.allLessons.size
                val done = level.allLessons.count { it.id in progress.completedLessons }
                val unlocked = level.id in progress.unlockedLevels
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${if (unlocked) level.emoji else "🔒"} ${level.title}", fontSize = 14.sp)
                    Text(
                        if (!unlocked) "Bloqueado" else if (done == total) "✅" else "$done/$total",
                        fontWeight = FontWeight.Medium,
                        color = if (done == total) GreenPrimary else TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    value: String,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = LinuxCard),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
