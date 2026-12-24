package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.linuxlingo.app.data.InteractiveLessonEngine
import com.linuxlingo.app.data.Lesson
import com.linuxlingo.app.data.LessonType
import com.linuxlingo.app.data.ProgressRules
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.Tag
import com.linuxlingo.app.ui.components.TerminalPane
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurpleGlow
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.TerminalPrompt
import com.linuxlingo.app.ui.theme.TerminalText
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

@Composable
fun LessonIntroScreen(
    lesson: Lesson,
    expressLesson: Lesson? = null,
    currentCrowns: Int,
    alreadyCompleted: Boolean = false,
    maxCrowns: Int,
    windowInfo: WindowInfo,
    onStart: (expressMode: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCheckpoint = lesson.type == LessonType.CHECKPOINT
    val canUseExpress = !isCheckpoint &&
        expressLesson != null &&
        expressLesson.questions.size < lesson.questions.size

    var useExpress by remember(lesson.id, canUseExpress) { mutableStateOf(canUseExpress) }
    val activeLesson = if (useExpress && expressLesson != null) expressLesson else lesson

    val theoryCount = activeLesson.questions.count { it.type == QuestionType.THEORY }
    val assembleCount = activeLesson.questions.count { it.type == QuestionType.ASSEMBLE_COMMAND }
    val otherCount = activeLesson.questions.size - theoryCount - assembleCount
    val shownXp = ProgressRules.lessonXp(lesson.xpReward, firstTime = !alreadyCompleted)
    val durationLabel = InteractiveLessonEngine.estimateDurationLabel(activeLesson.questions.size)
    val keyCommands = remember(lesson.id) { InteractiveLessonEngine.extractKeyCommands(lesson, maxCount = 4) }

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            IconButton(onClick = onBack, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextPrimary)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = windowInfo.horizontalPadding)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = lesson.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Tux(width = 92.dp, mood = if (currentCrowns > 0) TuxMood.Happy else TuxMood.Neutral)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isCheckpoint) Tag("Examen", LinuxAccent, icon = Icons.Default.EmojiEvents)
                    Tag(durationLabel.removePrefix("~"), TextSecondary, icon = Icons.Default.Schedule)
                    Tag("$shownXp XP", BlueXp, icon = Icons.Default.Bolt)
                    if (currentCrowns > 0) Tag("$currentCrowns/$maxCrowns", LinuxAccent, icon = Icons.Default.Star)
                }

                if (canUseExpress && expressLesson != null) {
                    Spacer(Modifier.height(28.dp))
                    Text("¿Cuánto tiempo tienes?", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SessionModeCard(
                            icon = Icons.Default.Bolt,
                            title = "Express",
                            subtitle = "${expressLesson.questions.size} pasos",
                            selected = useExpress,
                            onClick = { useExpress = true },
                            modifier = Modifier.weight(1f)
                        )
                        SessionModeCard(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "Completa",
                            subtitle = "${lesson.questions.size} pasos",
                            selected = !useExpress,
                            onClick = { useExpress = false },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (keyCommands.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    Text("Comandos que practicarás", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(10.dp))
                    TerminalPane {
                        keyCommands.forEach { cmd ->
                            Row(Modifier.padding(vertical = 4.dp)) {
                                Text("$ ", style = MaterialTheme.typography.bodyMedium, fontFamily = JetBrainsMono, color = TerminalPrompt)
                                Text(cmd, style = MaterialTheme.typography.bodyMedium, fontFamily = JetBrainsMono, color = TerminalText)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
                Text("En esta sesión", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                if (theoryCount > 0) {
                    ObjectiveRow(Icons.Default.Lightbulb, if (theoryCount == 1) "1 concepto explicado con ejemplos" else "$theoryCount conceptos explicados con ejemplos")
                }
                if (assembleCount > 0) {
                    ObjectiveRow(Icons.Default.Extension, if (assembleCount == 1) "1 comando para armar por piezas" else "$assembleCount comandos para armar por piezas")
                }
                if (otherCount > 0) {
                    ObjectiveRow(Icons.Default.Checklist, if (otherCount == 1) "1 pregunta de comprobación" else "$otherCount preguntas de comprobación")
                }
                Spacer(Modifier.height(20.dp))
            }

            KeyButton(
                text = if (isCheckpoint) "Empezar examen" else "Empezar",
                onClick = { onStart(useExpress) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = windowInfo.horizontalPadding, vertical = 14.dp)
            )
        }
    }
}

@Composable
private fun SessionModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) LinuxPurpleGlow else LinuxCard,
        border = if (selected) BorderStroke(2.dp, LinuxPurpleLight) else null
    ) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = if (selected) LinuxPurpleLight else TextSecondary)
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

@Composable
private fun ObjectiveRow(icon: ImageVector, text: String) {
    Row(Modifier.padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = LinuxPurpleLight, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}
