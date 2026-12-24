package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.Question
import com.linuxlingo.app.data.QuestionBuilders
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.ProgressTrack
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurpleGlow
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.TextPrimary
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
        modifier = Modifier.fillMaxSize().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Tux(width = 176.dp, mood = TuxMood.Happy)
            Spacer(Modifier.height(32.dp))
            Text("LinuxSellQ", style = MaterialTheme.typography.displaySmall, color = TextPrimary)
            Spacer(Modifier.height(12.dp))
            Text(
                "Aprende Linux desde cero hasta administrar servidores, con lecciones de tres minutos y una terminal de práctica.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
        Text("¿Has usado Linux antes?", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Spacer(Modifier.height(16.dp))
        KeyButton("No, empezar desde cero", { onKnowsLinux(false) }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        KeyButton(
            "Sí, hacer la prueba de nivel", { onKnowsLinux(true) }, Modifier.fillMaxWidth(), tone = KeyTone.Neutral
        )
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
    Column(Modifier.fillMaxSize().padding(vertical = 16.dp)) {
        Text(
            "Prueba de nivel · ${questionIndex + 1} de $total",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(Modifier.height(10.dp))
        ProgressTrack((questionIndex + 1f) / total)

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(28.dp))
            Text(question.text, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(20.dp))
            question.options.forEachIndexed { index, option ->
                val selected = selectedOption == index
                Surface(
                    selected = selected,
                    onClick = { onSelect(index) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) LinuxPurpleGlow else LinuxCard,
                    border = if (selected) BorderStroke(2.dp, LinuxPurpleLight) else null
                ) {
                    Text(
                        option.text,
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        KeyButton(
            text = if (questionIndex < total - 1) "Siguiente" else "Ver resultado",
            onClick = onNext,
            enabled = selectedOption >= 0,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ResultStep(knowsLinux: Boolean, score: Int, total: Int, onContinue: () -> Unit) {
    // Debe describir lo que hace ProgressRepository.applyPlacementSkip
    val skipped = if (knowsLinux) ProgressRepository.lessonsSkippedForScore(score) else 0

    Column(
        modifier = Modifier.fillMaxSize().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Tux(width = 160.dp, mood = TuxMood.Celebrating)
            Spacer(Modifier.height(28.dp))
            Text(
                if (knowsLinux) "$score de $total aciertos" else "Todo listo",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text(
                when {
                    !knowsLinux -> "Tu primera lección explica qué es Linux. No necesitas saber nada antes."
                    skipped > 0 -> "Damos por superadas las primeras $skipped lecciones. Puedes repasarlas cuando quieras."
                    else -> "Empezarás por la primera lección para fijar bien los fundamentos."
                },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
        }
        KeyButton("Empezar", onContinue, Modifier.fillMaxWidth())
    }
}
