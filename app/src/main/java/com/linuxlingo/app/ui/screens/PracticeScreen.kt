package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.theme.GreenDark
import com.linuxlingo.app.ui.theme.GreenPrimary
import com.linuxlingo.app.ui.theme.GreenSurface
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

@Composable
fun PracticeScreen(
    progress: UserProgress,
    canPractice: Boolean,
    reviewDueCount: Int = 0,
    onStartPractice: () -> Unit,
    onStartReview: () -> Unit = {},
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(windowInfo.horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🔄", fontSize = 72.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Modo Práctica",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = com.linuxlingo.app.ui.theme.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Repasa 15 preguntas aleatorias de las lecciones que ya completaste. Gana XP sin perder el progreso del camino.",
                textAlign = TextAlign.Center,
                color = TextSecondary,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GreenSurface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Lecciones completadas: ${progress.completedLessons.size}", fontWeight = FontWeight.Medium)
                    Text("XP de práctica: hasta +15 por sesión", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (reviewDueCount > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GreenSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("🔄 Repaso inteligente", fontWeight = FontWeight.Bold, color = com.linuxlingo.app.ui.theme.LinuxPurpleLight)
                        Text("$reviewDueCount preguntas pendientes", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onStartReview,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("REPASAR AHORA", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = onStartPractice,
                enabled = canPractice,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenPrimary,
                    disabledContainerColor = Color.LightGray
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    if (canPractice) "EMPEZAR PRÁCTICA" else "COMPLETA UNA LECCIÓN PRIMERO",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
