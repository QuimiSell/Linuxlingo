package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.Lesson
import com.linuxlingo.app.data.LessonType
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.GreenDark
import com.linuxlingo.app.ui.theme.GreenPrimary
import com.linuxlingo.app.ui.theme.GreenSurface
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

@Composable
fun LessonIntroScreen(
    lesson: Lesson,
    currentCrowns: Int,
    maxCrowns: Int,
    windowInfo: WindowInfo,
    onStart: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val commandCount = lesson.questions.count { it.type == QuestionType.TYPE_COMMAND }
    val isCheckpoint = lesson.type == LessonType.CHECKPOINT

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text(
                    text = if (isCheckpoint) "Examen" else "Lección",
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 16.dp)
            ) {
                Text(
                    text = if (isCheckpoint) "🎓" else "📖",
                    fontSize = 56.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = lesson.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = com.linuxlingo.app.ui.theme.TextPrimary
                )
                Text(
                    text = lesson.description,
                    fontSize = 16.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GreenSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Objetivos", fontWeight = FontWeight.Bold, color = com.linuxlingo.app.ui.theme.LinuxAccent)
                        Spacer(modifier = Modifier.height(8.dp))
                        ObjectiveRow("📝", "${lesson.questions.size} preguntas")
                        ObjectiveRow("⚡", "+${lesson.xpReward} XP al completar")
                        if (commandCount > 0) {
                            ObjectiveRow("⌨️", "$commandCount ejercicios de terminal")
                        }
                        if (currentCrowns > 0) {
                            ObjectiveRow("👑", "Coronas actuales: ${"👑".repeat(currentCrowns)}")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LinuxCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Recompensas", fontWeight = FontWeight.Bold, color = com.linuxlingo.app.ui.theme.LinuxPurpleLight)
                            Text("Gana coronas y XP", fontSize = 13.sp, color = TextSecondary)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("+${lesson.xpReward} XP", color = BlueXp, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("👑".repeat(maxCrowns.coerceAtMost(3)), fontSize = 18.sp)
                        }
                    }
                }

                if (commandCount > 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Terminal, null, tint = OrangeStreak, modifier = Modifier.size(24.dp))
                            Text(
                                "Incluye práctica en terminal simulada",
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onStart,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 20.dp)
                    .height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LinuxPurple),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("EMPEZAR", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}

@Composable
private fun ObjectiveRow(emoji: String, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 18.sp)
        Text(text, modifier = Modifier.padding(start = 12.dp), fontSize = 15.sp)
    }
}
