package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.Question
import com.linuxlingo.app.data.QuestionBuilders
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.theme.GreenDark
import com.linuxlingo.app.ui.theme.GreenPrimary
import com.linuxlingo.app.ui.theme.GreenSurface
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

private enum class OnboardingStep { WELCOME, PLACEMENT, RESULT }

private val placementQuestions: List<Question> = listOf(
    QuestionBuilders.mc(
        "¿Qué es el kernel de Linux?",
        "El núcleo del sistema operativo",
        "Un editor de texto",
        "Un navegador web",
        "Un antivirus",
        "El kernel gestiona hardware, memoria y procesos."
    ),
    QuestionBuilders.mc(
        "¿Qué comando muestra el directorio actual?",
        "pwd",
        "ls",
        "cd",
        "cat",
        "pwd (print working directory) muestra la ruta del directorio actual."
    ),
    QuestionBuilders.mc(
        "¿Qué hace el comando 'ls'?",
        "Lista archivos y carpetas",
        "Elimina archivos",
        "Copia archivos",
        "Edita archivos",
        "ls lista el contenido de un directorio."
    ),
    QuestionBuilders.mc(
        "¿Qué significa 'sudo'?",
        "Ejecutar como superusuario",
        "Suspender el sistema",
        "Apagar el equipo",
        "Buscar archivos",
        "sudo permite ejecutar comandos con privilegios de administrador."
    ),
    QuestionBuilders.mc(
        "¿Qué comando crea un directorio?",
        "mkdir",
        "touch",
        "rm",
        "grep",
        "mkdir crea directorios nuevos."
    ),
    QuestionBuilders.mc(
        "¿Qué hace 'cat archivo.txt'?",
        "Muestra el contenido del archivo",
        "Elimina el archivo",
        "Renombra el archivo",
        "Comprime el archivo",
        "cat concatena y muestra el contenido de archivos."
    )
)

@Composable
fun OnboardingScreen(
    windowInfo: WindowInfo,
    onComplete: (placementScore: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by rememberSaveable { mutableStateOf(OnboardingStep.WELCOME) }
    var knowsLinux by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var questionIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableIntStateOf(-1) }
    var correctCount by rememberSaveable { mutableIntStateOf(0) }

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .background(MaterialTheme.colorScheme.background)
                .padding(windowInfo.horizontalPadding)
        ) {
            when (step) {
                OnboardingStep.WELCOME -> WelcomeStep(
                    onKnowsLinux = { answer ->
                        knowsLinux = answer
                        step = if (answer) OnboardingStep.PLACEMENT else OnboardingStep.RESULT
                    }
                )
                OnboardingStep.PLACEMENT -> PlacementStep(
                    question = placementQuestions[questionIndex],
                    questionIndex = questionIndex,
                    total = placementQuestions.size,
                    selectedOption = selectedOption,
                    onSelect = { selectedOption = it },
                    onNext = {
                        if (selectedOption >= 0 && placementQuestions[questionIndex].options[selectedOption].isCorrect) {
                            correctCount++
                        }
                        if (questionIndex < placementQuestions.size - 1) {
                            questionIndex++
                            selectedOption = -1
                        } else {
                            step = OnboardingStep.RESULT
                        }
                    }
                )
                OnboardingStep.RESULT -> ResultStep(
                    knowsLinux = knowsLinux == true,
                    score = correctCount,
                    total = placementQuestions.size,
                    onContinue = { onComplete(if (knowsLinux == true) correctCount else 0) }
                )
            }
        }
    }
}

@Composable
private fun WelcomeStep(onKnowsLinux: (Boolean) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🐧", fontSize = 80.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "¡Bienvenido a LinuxLingo!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = GreenDark,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Aprende Linux jugando, con ejercicios interactivos y una terminal simulada.",
            textAlign = TextAlign.Center,
            color = TextSecondary,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(48.dp))
        Text("¿Ya conoces Linux?", fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = GreenDark)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onKnowsLinux(true) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LinuxPurple),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Sí, quiero una prueba de nivel", fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { onKnowsLinux(false) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("No, empezar desde cero", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PlacementStep(
    question: Question,
    questionIndex: Int,
    total: Int,
    selectedOption: Int,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(vertical = 24.dp)) {
        Text("Prueba de nivel", fontWeight = FontWeight.Bold, color = GreenDark, fontSize = 14.sp)
        LinearProgressIndicator(
            progress = { (questionIndex + 1).toFloat() / total },
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(8.dp),
            color = LinuxPurple
        )
        Text("Pregunta ${questionIndex + 1} de $total", color = TextSecondary, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = LinuxCard),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                question.text,
                modifier = Modifier.padding(24.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 26.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            question.options.forEachIndexed { index, option ->
                val isSelected = selectedOption == index
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(2.dp, if (isSelected) LinuxPurple else LinuxBorder, RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) LinuxPurple.copy(0.15f) else LinuxCard,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(index) }
                        .padding(18.dp)
                ) {
                    Text(option.text, fontSize = 16.sp)
                }
            }
        }

        Button(
            onClick = onNext,
            enabled = selectedOption >= 0,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LinuxPurple),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                if (questionIndex < total - 1) "SIGUIENTE" else "VER RESULTADO",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ResultStep(
    knowsLinux: Boolean,
    score: Int,
    total: Int,
    onContinue: () -> Unit
) {
    val levelText = when {
        !knowsLinux -> "Empezarás desde el nivel básico. ¡Perfecto para aprender paso a paso!"
        score >= 5 -> "¡Excelente! Saltarás algunas lecciones iniciales."
        score >= 3 -> "¡Buen nivel! Comenzarás con un avance moderado."
        else -> "Empezarás desde el principio para reforzar fundamentos."
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(if (knowsLinux) "📊" else "🚀", fontSize = 72.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            if (knowsLinux) "Resultado: $score / $total" else "¡Listo para aprender!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = GreenDark
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = GreenSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                levelText,
                modifier = Modifier.padding(24.dp),
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = GreenDark
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LinuxPurple),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("¡EMPEZAR!", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}
