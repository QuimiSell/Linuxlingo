package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.ui.components.IconTile
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

@Composable
fun PracticeScreen(
    progress: UserProgress,
    canPractice: Boolean,
    reviewDueCount: Int = 0,
    onStartPractice: () -> Unit,
    onStartReview: () -> Unit = {},
    onGoToLessons: () -> Unit = {},
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = windowInfo.horizontalPadding, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Practicar", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Afianza lo aprendido sin avanzar en el camino. Ganas hasta 15 XP por sesión.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.width(16.dp))
                Tux(width = 88.dp, mood = if (canPractice) TuxMood.Happy else TuxMood.Neutral)
            }
            Spacer(Modifier.height(24.dp))

            if (!canPractice) {
                Panel(Modifier.fillMaxWidth()) {
                    Text("Aún no hay nada que repasar", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Completa tu primera lección y aquí aparecerán sus ejercicios.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(16.dp))
                    KeyButton("Ir a las lecciones", onGoToLessons, Modifier.fillMaxWidth())
                }
                return@Column
            }

            PracticeOption(
                icon = Icons.Default.Replay,
                tint = OrangeStreak,
                title = "Repaso inteligente",
                body = when (reviewDueCount) {
                    0 -> "Estás al día. Las preguntas vuelven justo cuando empiezas a olvidarlas."
                    1 -> "1 pregunta te toca hoy, según tus respuestas anteriores."
                    else -> "$reviewDueCount preguntas te tocan hoy, según tus respuestas anteriores."
                },
                action = if (reviewDueCount > 0) "Repasar ahora" else null,
                tone = KeyTone.Primary,
                onClick = onStartReview
            )
            Spacer(Modifier.height(14.dp))
            PracticeOption(
                icon = Icons.Default.Shuffle,
                tint = LinuxPurpleLight,
                title = "Práctica libre",
                body = if (progress.completedLessons.size == 1) "Preguntas al azar de la lección que completaste."
                else "15 preguntas al azar de tus ${progress.completedLessons.size} lecciones completadas.",
                action = "Empezar práctica",
                tone = if (reviewDueCount > 0) KeyTone.Neutral else KeyTone.Primary,
                onClick = onStartPractice
            )
        }
    }
}

@Composable
private fun PracticeOption(
    icon: ImageVector,
    tint: Color,
    title: String,
    body: String,
    action: String?,
    tone: KeyTone,
    onClick: () -> Unit
) {
    Panel(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon, tint)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(2.dp))
                Text(body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }
        action?.let {
            Spacer(Modifier.height(16.dp))
            KeyButton(it, onClick, Modifier.fillMaxWidth(), tone = tone)
        }
    }
}
