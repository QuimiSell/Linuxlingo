package com.linuxlingo.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.InteractiveLessonEngine
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.Question
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.data.TerminalSimulator
import com.linuxlingo.app.data.plural
import com.linuxlingo.app.ui.components.IconTile
import com.linuxlingo.app.ui.components.InteractiveCommandAnatomy
import com.linuxlingo.app.ui.components.InteractiveHintReveal
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.components.ProgressTrack
import com.linuxlingo.app.ui.components.QuestionTypeBadge
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.RichLinuxText
import com.linuxlingo.app.ui.components.TerminalCommandInput
import com.linuxlingo.app.ui.components.TerminalPane
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.components.achievementIcon
import com.linuxlingo.app.ui.components.plainTitle
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxBackground
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxCardHigh
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleGlow
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalBackground
import com.linuxlingo.app.ui.theme.TerminalPanel
import com.linuxlingo.app.ui.theme.TerminalPrompt
import com.linuxlingo.app.ui.theme.TerminalText
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo
import com.linuxlingo.app.ui.util.formatHeartCountdown
import com.linuxlingo.app.viewmodel.QuizState
import com.linuxlingo.app.viewmodel.QuizUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QuizScreen(
    quizState: QuizUiState,
    hearts: Int,
    currentQuestion: Question?,
    isOwnerTokenActive: Boolean = false,
    windowInfo: WindowInfo,
    onSelectOption: (Int) -> Unit,
    onCommandChange: (String) -> Unit,
    onAddToken: (String) -> Unit = {},
    onRemoveToken: (Int) -> Unit = {},
    onResetTokens: () -> Unit = {},
    onSubmit: () -> Unit,
    onRetry: () -> Unit = {},
    onNext: () -> Unit,
    onExit: () -> Unit,
    onNextLesson: (String) -> Unit = {},
    getHeartCountdownMs: () -> Long = { 0L },
    canSubmit: Boolean,
    getAchievementTitle: (String) -> String = { it },
    isNextLessonUnlocked: () -> Boolean = { false }
) {
    val lesson = quizState.lesson ?: return
    val totalQuestions = lesson.questions.size
    val testableQuestionsCount = remember(lesson) {
        lesson.questions.count { it.type != QuestionType.THEORY }.coerceAtLeast(1)
    }
    val progress = (quizState.currentQuestionIndex + 1).toFloat() / totalQuestions.coerceAtLeast(1)
    var showExitDialog by remember { mutableStateOf(false) }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("¿Salir de la lección?", fontWeight = FontWeight.Bold) },
            text = { Text("Perderás lo avanzado en esta sesión. Podrás empezarla de nuevo cuando quieras.") },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedHeart, contentColor = KeyTone.Danger.content)
                ) {
                    Text("Salir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Seguir en la lección")
                }
            }
        )
    }

    ResponsiveContainer(windowInfo = windowInfo) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val onExitTopBar = remember { { showExitDialog = true } }
            val inProgress = quizState.quizState != QuizState.COMPLETED && quizState.quizState != QuizState.NO_HEARTS
            if (inProgress) QuizTopBar(
                currentStep = quizState.currentQuestionIndex + 1,
                totalSteps = totalQuestions,
                progress = progress,
                hearts = hearts,
                currentCombo = quizState.currentCombo,
                isOwnerTokenActive = isOwnerTokenActive,
                onExit = onExitTopBar
            )

            when (quizState.quizState) {
                QuizState.QUESTION, QuizState.CORRECT, QuizState.INCORRECT -> {
                    currentQuestion?.let { question ->
                        QuestionContent(
                            question = question,
                            questionNumber = quizState.currentQuestionIndex + 1,
                            selectedIndex = quizState.selectedOptionIndex,
                            commandInput = quizState.commandInput,
                            assembledTokens = quizState.assembledTokens,
                            availableTokens = quizState.availableTokens,
                            quizState = quizState.quizState,
                            currentCombo = quizState.currentCombo,
                            terminalOutput = quizState.terminalOutput,
                            windowInfo = windowInfo,
                            onSelectOption = onSelectOption,
                            onCommandChange = onCommandChange,
                            onAddToken = onAddToken,
                            onRemoveToken = onRemoveToken,
                            onResetTokens = onResetTokens,
                            onSubmit = onSubmit,
                            onRetry = onRetry,
                            onNext = onNext,
                            canSubmit = canSubmit
                        )
                    }
                }
                QuizState.COMPLETED -> {
                    CompletedContent(
                        lessonTitle = lesson.title,
                        correctCount = testableQuestionsCount - quizState.missedQuestions.size,
                        totalQuestions = testableQuestionsCount,
                        maxCombo = quizState.maxCombo,
                        earnedXp = quizState.earnedXp,
                        crownsBefore = quizState.crownsBefore,
                        crownsAfter = quizState.crownsAfter,
                        newAchievements = quizState.newAchievements,
                        nextLessonId = quizState.nextLessonId,
                        getAchievementTitle = getAchievementTitle,
                        isNextLessonUnlocked = isNextLessonUnlocked,
                        onExit = onExit,
                        onNextLesson = onNextLesson
                    )
                }
                QuizState.NO_HEARTS -> {
                    NoHeartsContent(getHeartCountdownMs = getHeartCountdownMs, onExit = onExit)
                }
            }
        }
    }
}

@Composable
private fun QuizTopBar(
    currentStep: Int,
    totalSteps: Int,
    progress: Float,
    hearts: Int,
    currentCombo: Int = 0,
    isOwnerTokenActive: Boolean = false,
    onExit: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onExit) {
            Icon(Icons.Default.Close, contentDescription = "Salir", tint = TextSecondary)
        }
        ProgressTrack(
            fraction = progress,
            height = 14.dp,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .semantics { contentDescription = "Paso $currentStep de $totalSteps" }
        )
        AnimatedVisibility(visible = currentCombo >= 2, enter = fadeIn() + scaleIn(), exit = fadeOut()) {
            CounterLabel(Icons.Default.LocalFireDepartment, "$currentCombo", OrangeStreak, "$currentCombo aciertos seguidos")
        }
        CounterLabel(
            Icons.Default.Favorite,
            if (isOwnerTokenActive) "∞" else "$hearts",
            RedHeart,
            if (isOwnerTokenActive) "Vidas infinitas" else plural(hearts, "vida", "vidas")
        )
    }
}

@Composable
private fun CounterLabel(icon: ImageVector, value: String, color: Color, description: String) {
    Row(
        Modifier.padding(start = 10.dp).semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontFamily = JetBrainsMono, color = color)
    }
}

@Composable
private fun QuestionContent(
    question: Question,
    questionNumber: Int,
    selectedIndex: Int?,
    commandInput: String,
    assembledTokens: List<String>,
    availableTokens: List<String>,
    quizState: QuizState,
    currentCombo: Int,
    terminalOutput: String,
    windowInfo: WindowInfo,
    onSelectOption: (Int) -> Unit,
    onCommandChange: (String) -> Unit,
    onAddToken: (String) -> Unit,
    onRemoveToken: (Int) -> Unit,
    onResetTokens: () -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    onNext: () -> Unit,
    canSubmit: Boolean
) {
    val showResult = quizState == QuizState.CORRECT || quizState == QuizState.INCORRECT
    val horizontalPad = windowInfo.horizontalPadding
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    LaunchedEffect(question.id, questionNumber) {
        scrollState.scrollTo(0)
    }

    LaunchedEffect(showResult) {
        if (showResult) {
            keyboardController?.hide()
            focusManager.clearFocus()
            haptic.performHapticFeedback(
                if (quizState == QuizState.CORRECT) HapticFeedbackType.LongPress
                else HapticFeedbackType.TextHandleMove
            )
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    val isTheory = question.type == QuestionType.THEORY
    val isAssemble = question.type == QuestionType.ASSEMBLE_COMMAND
    val usesOptions = question.type in listOf(
        QuestionType.MULTIPLE_CHOICE,
        QuestionType.PREDICT_OUTPUT,
        QuestionType.MATCH_COMMAND
    )
    val usesCommandInput = question.type in listOf(
        QuestionType.TYPE_COMMAND,
        QuestionType.FILL_FLAG
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showResult) {
                InteractiveFeedbackSheet(
                    isCorrect = quizState == QuizState.CORRECT,
                    currentCombo = currentCombo,
                    explanation = question.explanation,
                    correctAnswer = when {
                        usesOptions -> question.options.find { it.isCorrect }?.text
                        isAssemble -> question.acceptedCommands.firstOrNull()
                        question.type == QuestionType.TYPE_COMMAND -> question.acceptedCommands.firstOrNull()
                        question.type == QuestionType.FILL_FLAG -> "${question.fillFlagPrefix}${question.acceptedCommands.firstOrNull() ?: ""}"
                        else -> null
                    },
                    isAnswerCommand = !usesOptions || question.type == QuestionType.MATCH_COMMAND,
                    onContinue = onNext,
                    onRetry = onRetry,
                    horizontalPad = horizontalPad
                )
            } else {
                KeyButton(
                    text = if (isTheory) "Continuar" else "Comprobar",
                    onClick = if (isTheory) onNext else onSubmit,
                    enabled = isTheory || canSubmit,
                    modifier = Modifier
                        .imePadding()
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad, vertical = 14.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = horizontalPad, vertical = 12.dp)
        ) {
            QuestionTypeBadge(type = question.type)
            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = questionNumber,
                transitionSpec = {
                    // La salida es inmediata: ambos lados leen la pregunta actual y se verían duplicados
                    (slideInHorizontally(tween(240)) { it / 5 } + fadeIn(tween(240))) togetherWith fadeOut(tween(1))
                },
                label = "quiz_step_transition"
            ) { _ ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    when {
                        // 1. INTERACTIVE THEORY STEP (Hackfy-style Rich Micro-Lesson + Command Anatomy)
                        isTheory -> {
                            InteractiveTheoryCard(
                                question = question,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // 2. TOKEN BUILDER (ASSEMBLE COMMAND with FlowRow & tactile keycaps)
                        isAssemble -> {
                            CommandAssemblyCard(
                                question = question,
                                assembledTokens = assembledTokens,
                                availableTokens = availableTokens,
                                showResult = showResult,
                                terminalOutput = terminalOutput,
                                onAddToken = onAddToken,
                                onRemoveToken = onRemoveToken,
                                onResetTokens = onResetTokens,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // 3. FILL FLAG (Tactile quick-choice chips — zero keyboard friction!)
                        question.type == QuestionType.FILL_FLAG -> {
                            FillFlagTapCard(
                                question = question,
                                selectedValue = commandInput,
                                showResult = showResult,
                                isCorrect = if (showResult) (quizState == QuizState.CORRECT) else null,
                                terminalOutput = terminalOutput,
                                onSelectValue = onCommandChange,
                                onSubmit = onSubmit,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // 4. COMMAND INPUT (fallback for rare manual commands)
                        usesCommandInput -> {
                            Text(
                                text = question.text,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 29.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(bottom = 14.dp)
                            )

                            val prefix = if (question.type == QuestionType.FILL_FLAG) {
                                question.fillFlagPrefix
                            } else "$ "

                            TerminalCommandInput(
                                value = commandInput,
                                onValueChange = onCommandChange,
                                enabled = !showResult,
                                onSubmit = onSubmit,
                                showHint = false,
                                hint = question.hint,
                                prefix = prefix,
                                placeholder = if (question.type == QuestionType.FILL_FLAG) "bandera..." else "escribe el comando...",
                                output = terminalOutput.takeIf { showResult && it.isNotBlank() },
                                isCorrect = if (showResult) (quizState == QuizState.CORRECT) else null
                            )

                            if (!showResult) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HackerQuickToolbar(
                                    onInsert = { symbol ->
                                        val needsSpace = commandInput.isNotEmpty() &&
                                            !commandInput.endsWith(" ") &&
                                            !commandInput.endsWith("/") &&
                                            !commandInput.endsWith("-") &&
                                            symbol !in setOf("/", "-")
                                        val updated = if (needsSpace) "$commandInput $symbol" else "$commandInput$symbol"
                                        onCommandChange(updated)
                                    }
                                )

                                if (question.hint.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    InteractiveHintReveal(
                                        hint = question.hint,
                                        resetKey = question.id
                                    )
                                }
                            }
                        }

                        // 4. MULTIPLE CHOICE / PREDICT OUTPUT / MATCH COMMAND
                        usesOptions -> {
                            Text(
                                text = question.text,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 29.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (question.type == QuestionType.PREDICT_OUTPUT && question.commandSnippet.isNotBlank()) {
                                val simulatedOutput = remember(question.id, showResult) {
                                    if (showResult) {
                                        val res = TerminalSimulator.runCommand(
                                            question.commandSnippet,
                                            question.simulationContext
                                        )
                                        res.takeIf { it.isNotBlank() && !it.startsWith("bash:") }
                                    } else null
                                }
                                val isErrorOut = simulatedOutput != null && (
                                    simulatedOutput.contains("No existe", ignoreCase = true) ||
                                        simulatedOutput.contains("Error", ignoreCase = true) ||
                                        simulatedOutput.contains("no se puede", ignoreCase = true) ||
                                        simulatedOutput.contains("Permiso denegado", ignoreCase = true) ||
                                        simulatedOutput.contains("no permitida", ignoreCase = true)
                                    )

                                Spacer(modifier = Modifier.height(14.dp))
                                TerminalPane {
                                    CommandLine(question.commandSnippet)
                                    if (!simulatedOutput.isNullOrBlank()) {
                                        CommandOutput(simulatedOutput, if (isErrorOut) OrangeStreak else TerminalText)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            val optionClickActions = remember(question.options, onSelectOption) {
                                List(question.options.size) { idx ->
                                    { onSelectOption(idx) }
                                }
                            }

                            question.options.forEachIndexed { index, option ->
                                val clickAction = optionClickActions.getOrElse(index) { { onSelectOption(index) } }
                                OptionCard(
                                    text = option.text,
                                    index = index,
                                    isSelected = selectedIndex == index,
                                    isCorrect = option.isCorrect,
                                    showResult = showResult,
                                    onClick = clickAction
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

/** Concepto con explicación, comando ejecutable y desglose de sus partes. */
@Composable
private fun InteractiveTheoryCard(question: Question, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    var liveOutput by remember(question.id) { mutableStateOf<String?>(null) }

    Column(modifier) {
        Text(
            text = plainTitle(question.theoryTitle.ifBlank { question.text }),
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary
        )
        Spacer(Modifier.height(12.dp))
        RichLinuxText(
            text = question.theoryConcept.ifBlank { question.explanation },
            fontSize = 16.sp,
            lineHeight = 25.sp,
            color = Color(0xFFCBC8D8),
            boldColor = TextPrimary
        )

        if (question.theoryCode.isNotBlank()) {
            Spacer(Modifier.height(20.dp))
            TerminalPane(status = if (liveOutput != null) "ejecutado" else null) {
                CommandLine(question.theoryCode)
                val output = liveOutput ?: question.theoryOutput
                if (output.isNotBlank()) CommandOutput(output)
                Spacer(Modifier.height(12.dp))
                KeyButton(
                    text = if (liveOutput != null) "Repetir" else "Ejecutar",
                    icon = Icons.Default.PlayArrow,
                    tone = KeyTone.Neutral,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val res = TerminalSimulator.runCommand(question.theoryCode, question.simulationContext)
                        liveOutput = res.takeIf { it.isNotBlank() && !it.startsWith("bash:") }
                            ?: question.theoryOutput.ifBlank { "(sin salida: el comando terminó bien)" }
                    }
                )
            }
            Spacer(Modifier.height(14.dp))
            InteractiveCommandAnatomy(commandSnippet = question.theoryCode)
        }

        if (question.theoryTip.isNotBlank()) {
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF2A2115), RoundedCornerShape(16.dp)).padding(16.dp)
            ) {
                Icon(Icons.Default.Lightbulb, null, tint = LinuxAccent, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                RichLinuxText(
                    text = plainTitle(question.theoryTip),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Color(0xFFF3DFBC),
                    boldColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CommandLine(command: String) {
    Row {
        Text("$ ", color = TerminalPrompt, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 22.sp)
        Text(command, color = TerminalText, fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 22.sp)
    }
}

@Composable
private fun CommandOutput(output: String, color: Color = TextSecondary) {
    Text(
        output,
        color = color,
        fontFamily = JetBrainsMono,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

/**
 * Tactile Token Builder / Word Bank Card with FlowRow wrapping so every token stays visible.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommandAssemblyCard(
    question: Question,
    assembledTokens: List<String>,
    availableTokens: List<String>,
    showResult: Boolean,
    terminalOutput: String,
    onAddToken: (String) -> Unit,
    onRemoveToken: (Int) -> Unit,
    onResetTokens: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(modifier = modifier) {
        Text(
            text = question.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            lineHeight = 29.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Target Command Drop Slot
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = TerminalBackground),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.5.dp,
                if (assembledTokens.isNotEmpty()) LinuxAccent else LinuxBorder
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "usuario@linux: ~",
                        color = TerminalPrompt,
                        fontFamily = JetBrainsMono,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (assembledTokens.isNotEmpty() && !showResult) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onResetTokens()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Reiniciar",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (assembledTokens.isEmpty()) {
                    Text(
                        text = "Toca las piezas en orden",
                        color = TextSecondary,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        assembledTokens.forEachIndexed { index, token ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(LinuxPurple)
                                    .border(1.5.dp, LinuxPurpleLight, RoundedCornerShape(10.dp))
                                    .clickable(enabled = !showResult) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRemoveToken(index)
                                    }
                                    .padding(horizontal = 13.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = token,
                                    color = Color.White,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }

                if (showResult && terminalOutput.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = terminalOutput,
                        fontFamily = JetBrainsMono,
                        fontSize = 12.5.sp,
                        color = TerminalText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(TerminalPanel, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Piezas disponibles",
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Full-visibility FlowRow Word Bank (no hidden off-screen tokens!)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            availableTokens.forEach { token ->
                val chipColor = when {
                    token.startsWith("-") -> LinuxAccent
                    token in setOf("|", ">", ">>", "2>", "<") -> GreenSuccess
                    else -> Color.White
                }
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddToken(token)
                    },
                    enabled = !showResult,
                    color = LinuxCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, LinuxBorder),
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = token,
                        color = chipColor,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                    )
                }
            }
        }

        if (!showResult && question.hint.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            InteractiveHintReveal(
                hint = question.hint,
                resetKey = question.id
            )
        }
    }
}

/**
 * Tactile Fill-Flag Card: displays the terminal command with a highlighted blank slot
 * and 4 clickable chips underneath so users tap instead of fighting the mobile keyboard.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FillFlagTapCard(
    question: Question,
    selectedValue: String,
    showResult: Boolean,
    isCorrect: Boolean?,
    terminalOutput: String,
    onSelectValue: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val flagChoices = remember(question.id) { InteractiveLessonEngine.generateFlagChoices(question) }
    var useManualKeyboard by remember(question.id) { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(
            text = question.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            lineHeight = 29.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (useManualKeyboard) {
            TerminalCommandInput(
                value = selectedValue,
                onValueChange = onSelectValue,
                enabled = !showResult,
                onSubmit = onSubmit,
                showHint = false,
                hint = question.hint,
                prefix = question.fillFlagPrefix,
                placeholder = "bandera...",
                output = terminalOutput.takeIf { showResult && it.isNotBlank() },
                isCorrect = isCorrect
            )
        } else {
            val borderColor = when (isCorrect) {
                true -> GreenSuccess
                false -> RedHeart
                null -> if (selectedValue.isNotBlank()) LinuxAccent else LinuxBorder
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = TerminalBackground),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "usuario@linux: ~",
                            color = TerminalPrompt,
                            fontFamily = JetBrainsMono,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isCorrect != null) {
                            Text(
                                text = if (isCorrect) "Correcto" else "Incorrecto",
                                color = if (isCorrect) GreenSuccess else RedHeart,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = question.fillFlagPrefix,
                            color = LinuxAccent,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selectedValue.isNotBlank()) LinuxPurple else LinuxCardHigh
                                )
                                .border(
                                    1.5.dp,
                                    if (selectedValue.isNotBlank()) LinuxPurpleLight else LinuxAccent.copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable(enabled = !showResult && selectedValue.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectValue("")
                                }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = selectedValue.ifBlank { " ___ " },
                                color = if (selectedValue.isNotBlank()) Color.White else TextSecondary,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }

                    if (showResult && terminalOutput.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = terminalOutput,
                            fontFamily = JetBrainsMono,
                            fontSize = 12.5.sp,
                            color = TerminalText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TerminalPanel, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        )
                    }
                }
            }

            if (flagChoices.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Elige la que completa el comando",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    flagChoices.forEach { choice ->
                        val isPicked = selectedValue == choice
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectValue(if (isPicked) "" else choice)
                            },
                            enabled = !showResult,
                            color = if (isPicked) LinuxPurple else LinuxCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isPicked) 2.dp else 1.5.dp,
                                color = if (isPicked) LinuxAccent else LinuxBorder
                            ),
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = choice,
                                color = if (isPicked) Color.White else LinuxAccent,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!showResult) {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (question.hint.isNotBlank()) {
                        InteractiveHintReveal(
                            hint = question.hint,
                            resetKey = question.id
                        )
                    }
                }
                TextButton(onClick = { useManualKeyboard = !useManualKeyboard }) {
                    Text(
                        text = if (useManualKeyboard) "Usar opciones" else "Usar teclado",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

private val QUICK_SYMBOLS = listOf("-", "/", "|", ">", ">>", "~", "..", "-la", "sudo", "grep", "*")

/**
 * Mobile Hacker Toolbar for fast command symbols typing.
 */
@Composable
private fun HackerQuickToolbar(onInsert: (String) -> Unit) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        QUICK_SYMBOLS.forEach { sym ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(LinuxCardHigh)
                    .border(1.dp, LinuxBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onInsert(sym)
                    }
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Text(
                    text = sym,
                    color = LinuxAccent,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

private fun optionLetter(index: Int): String = when (index) {
    0 -> "A"
    1 -> "B"
    2 -> "C"
    3 -> "D"
    else -> "${index + 1}"
}

@Composable
private fun OptionCard(
    text: String,
    index: Int,
    isSelected: Boolean,
    isCorrect: Boolean,
    showResult: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val letter = optionLetter(index)

    val borderColor = when {
        showResult && isCorrect -> GreenSuccess
        showResult && isSelected && !isCorrect -> RedHeart
        isSelected -> LinuxPurpleLight
        else -> Color.Transparent
    }
    val bgColor = when {
        showResult && isCorrect -> GreenSuccess.copy(alpha = 0.16f)
        showResult && isSelected && !isCorrect -> Color(0xFF3D1F1F)
        isSelected -> LinuxPurpleGlow
        else -> LinuxCard
    }

    Card(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = !showResult,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        colors = CardDefaults.cardColors(
            containerColor = bgColor,
            disabledContainerColor = bgColor
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            showResult && isCorrect -> GreenSuccess
                            showResult && isSelected && !isCorrect -> RedHeart
                            isSelected -> LinuxPurple
                            else -> LinuxCardHigh
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        showResult && isCorrect -> "✓"
                        showResult && isSelected && !isCorrect -> "✗"
                        else -> letter
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = if (showResult && (isCorrect || isSelected)) LinuxBackground else Color.White
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = text,
                fontSize = 16.sp,
                lineHeight = 23.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun InteractiveFeedbackSheet(
    isCorrect: Boolean,
    currentCombo: Int,
    explanation: String,
    correctAnswer: String?,
    isAnswerCommand: Boolean,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
    horizontalPad: Dp
) {
    val accent = if (isCorrect) GreenSuccess else RedHeart
    Surface(
        color = if (isCorrect) Color(0xFF13291F) else Color(0xFF2E1719),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = horizontalPad, vertical = 18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    null, tint = accent, modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    when {
                        !isCorrect -> "Todavía no"
                        currentCombo >= 3 -> "$currentCombo aciertos seguidos"
                        else -> "Correcto"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = accent
                )
            }
            if (!isCorrect && !correctAnswer.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text("La respuesta es:", style = MaterialTheme.typography.bodySmall, color = Color(0xFFE5B9B9))
                Text(
                    correctAnswer,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = if (isAnswerCommand) JetBrainsMono else null,
                    color = Color.White
                )
            }
            if (explanation.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                RichLinuxText(
                    text = explanation,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    boldColor = Color.White
                )
            }
            Spacer(Modifier.height(16.dp))
            if (isCorrect) {
                KeyButton("Continuar", onContinue, Modifier.fillMaxWidth(), tone = KeyTone.Success)
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KeyButton("Saltar", onContinue, Modifier.weight(1f), tone = KeyTone.Neutral)
                    KeyButton("Reintentar", onRetry, Modifier.weight(1.6f), tone = KeyTone.Danger)
                }
            }
        }
    }
}

@Composable
private fun CompletedContent(
    lessonTitle: String,
    correctCount: Int,
    totalQuestions: Int,
    maxCombo: Int,
    earnedXp: Int,
    crownsBefore: Int,
    crownsAfter: Int,
    newAchievements: List<String>,
    nextLessonId: String?,
    getAchievementTitle: (String) -> String,
    isNextLessonUnlocked: () -> Boolean,
    onExit: () -> Unit,
    onNextLesson: (String) -> Unit
) {
    val animatedXp = remember { Animatable(0f) }
    val entrance = remember { Animatable(0.6f) }
    val accuracyPct = correctCount.coerceIn(0, totalQuestions) * 100 / totalQuestions.coerceAtLeast(1)

    LaunchedEffect(Unit) {
        launch { entrance.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 260f)) }
        animatedXp.animateTo(earnedXp.toFloat(), tween(900))
    }

    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Tux(
                width = 160.dp,
                mood = TuxMood.Celebrating,
                modifier = Modifier.graphicsLayer { scaleX = entrance.value; scaleY = entrance.value }
            )
            Spacer(Modifier.height(24.dp))
            Text(
                if (accuracyPct == 100) "Sin un solo fallo" else "Lección completada",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(lessonTitle, style = MaterialTheme.typography.bodyLarge, color = TextSecondary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompletionStat(Icons.Default.Bolt, "+${animatedXp.value.toInt()}", "XP", BlueXp, Modifier.weight(1f))
                CompletionStat(Icons.Default.TaskAlt, "$accuracyPct%", "A la primera", GreenSuccess, Modifier.weight(1f))
                CompletionStat(Icons.Default.LocalFireDepartment, "$maxCombo", "Seguidos", OrangeStreak, Modifier.weight(1f))
            }
            if (crownsAfter > 0) {
                Spacer(Modifier.height(20.dp))
                Row {
                    repeat(ProgressRepository.MAX_CROWNS) { i ->
                        Icon(Icons.Default.Star, null, tint = if (i < crownsAfter) LinuxAccent else LinuxCardHigh, modifier = Modifier.size(32.dp))
                    }
                }
                Text(
                    when {
                        crownsAfter >= ProgressRepository.MAX_CROWNS -> "Lección dominada"
                        crownsAfter > crownsBefore -> "Repítela para ganar otra estrella"
                        else -> "Dominio de la lección"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            newAchievements.forEach { id ->
                Spacer(Modifier.height(12.dp))
                Panel(Modifier.fillMaxWidth(), padding = 14.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(achievementIcon(id), LinuxAccent)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Logro desbloqueado", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(getAchievementTitle(id), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        val hasNext = nextLessonId != null && isNextLessonUnlocked()
        if (hasNext) {
            KeyButton("Siguiente lección", { nextLessonId?.let(onNextLesson) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
        }
        KeyButton(
            "Volver al inicio", onExit, Modifier.fillMaxWidth(),
            tone = if (hasNext) KeyTone.Neutral else KeyTone.Primary
        )
    }
}

@Composable
private fun CompletionStat(icon: ImageVector, value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Panel(modifier, padding = 12.dp) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, maxLines = 1)
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun NoHeartsContent(getHeartCountdownMs: () -> Long, onExit: () -> Unit) {
    val countdownMs by produceState(getHeartCountdownMs()) {
        while (true) {
            value = getHeartCountdownMs()
            delay(500)
        }
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Tux(width = 150.dp, mood = TuxMood.Sad)
            Spacer(Modifier.height(24.dp))
            Text("Te quedaste sin vidas", style = MaterialTheme.typography.headlineMedium, color = TextPrimary, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(
                "Recuperas una cada ${ProgressRepository.HEART_REGEN_HOURS} horas. Mientras tanto, la terminal y el manual siguen abiertos.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            Text("Próxima vida en", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(formatHeartCountdown(countdownMs), style = MaterialTheme.typography.displaySmall, color = LinuxAccent)
        }
        KeyButton("Volver al inicio", onExit, Modifier.fillMaxWidth())
    }
}
