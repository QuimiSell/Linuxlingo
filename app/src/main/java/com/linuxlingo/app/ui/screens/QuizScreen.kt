package com.linuxlingo.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.Question
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.ui.components.QuestionTypeBadge
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.TerminalCommandInput
import com.linuxlingo.app.ui.theme.GreenDark
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleDark
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.LinuxSurface
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalBackground
import com.linuxlingo.app.ui.util.WindowInfo
import com.linuxlingo.app.ui.util.formatHeartCountdown
import com.linuxlingo.app.viewmodel.QuizState
import com.linuxlingo.app.viewmodel.QuizUiState

@Composable
fun QuizScreen(
    quizState: QuizUiState,
    hearts: Int,
    currentQuestion: Question?,
    windowInfo: WindowInfo,
    onSelectOption: (Int) -> Unit,
    onCommandChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit,
    onNextLesson: (String) -> Unit = {},
    heartCountdownMs: Long,
    canSubmit: Boolean,
    getAchievementTitle: (String) -> String = { it },
    isNextLessonUnlocked: () -> Boolean = { false }
) {
    val lesson = quizState.lesson ?: return
    val totalQuestions = lesson.questions.size
    val progress = (quizState.currentQuestionIndex + 1).toFloat() / totalQuestions

    ResponsiveContainer(windowInfo = windowInfo) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
        ) {
            QuizTopBar(progress = progress, hearts = hearts, onExit = onExit)

            when (quizState.quizState) {
                QuizState.QUESTION, QuizState.CORRECT, QuizState.INCORRECT -> {
                    currentQuestion?.let { question ->
                        QuestionContent(
                            question = question,
                            questionNumber = quizState.currentQuestionIndex + 1,
                            totalQuestions = totalQuestions,
                            selectedIndex = quizState.selectedOptionIndex,
                            commandInput = quizState.commandInput,
                            quizState = quizState.quizState,
                            terminalOutput = quizState.terminalOutput,
                            windowInfo = windowInfo,
                            onSelectOption = onSelectOption,
                            onCommandChange = onCommandChange,
                            onSubmit = onSubmit,
                            onNext = onNext,
                            canSubmit = canSubmit
                        )
                    }
                }
                QuizState.COMPLETED -> {
                    CompletedContent(
                        correctCount = quizState.correctCount,
                        totalQuestions = totalQuestions,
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
                    NoHeartsContent(heartCountdownMs = heartCountdownMs, onExit = onExit)
                }
            }
        }
    }
}

@Composable
private fun QuizTopBar(progress: Float, hearts: Int, onExit: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LinuxSurface)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onExit) {
            Icon(Icons.Default.Close, contentDescription = "Salir", tint = MaterialTheme.colorScheme.onSurface)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.weight(1f).height(14.dp).padding(horizontal = 8.dp),
            color = LinuxPurple,
            trackColor = LinuxBorder
        )
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 12.dp)) {
            repeat(hearts.coerceAtMost(5)) { Text("❤️", fontSize = 14.sp) }
        }
    }
}

@Composable
private fun QuestionContent(
    question: Question,
    questionNumber: Int,
    totalQuestions: Int,
    selectedIndex: Int?,
    commandInput: String,
    quizState: QuizState,
    terminalOutput: String,
    windowInfo: WindowInfo,
    onSelectOption: (Int) -> Unit,
    onCommandChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    canSubmit: Boolean
) {
    val showResult = quizState != QuizState.QUESTION
    val horizontalPad = windowInfo.horizontalPadding
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    LaunchedEffect(showResult) {
        if (showResult) {
            keyboardController?.hide()
            focusManager.clearFocus()
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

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
            Surface(color = LinuxSurface, shadowElevation = 16.dp, tonalElevation = 8.dp) {
                ActionButtonBar(
                    quizState = quizState,
                    canSubmit = canSubmit,
                    onSubmit = onSubmit,
                    onNext = onNext,
                    horizontalPad = horizontalPad,
                    modifier = Modifier.navigationBarsPadding().imePadding()
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = horizontalPad, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pregunta $questionNumber de $totalQuestions",
                    color = LinuxAccent,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                QuestionTypeBadge(type = question.type)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LinuxCard),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = question.text,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (question.type == QuestionType.PREDICT_OUTPUT && question.commandSnippet.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "$ ${question.commandSnippet}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 16.sp,
                            color = LinuxAccent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(TerminalBackground, RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            when {
                usesCommandInput -> {
                    val prefix = if (question.type == QuestionType.FILL_FLAG) {
                        "${question.fillFlagPrefix}"
                    } else "$ "
                    TerminalCommandInput(
                        value = commandInput,
                        onValueChange = onCommandChange,
                        enabled = !showResult,
                        onSubmit = onSubmit,
                        showHint = !showResult && question.hint.isNotBlank(),
                        hint = question.hint,
                        prefix = prefix,
                        placeholder = if (question.type == QuestionType.FILL_FLAG) "bandera..." else "escribe el comando aquí...",
                        output = terminalOutput.takeIf { showResult && it.isNotBlank() },
                        isCorrect = if (showResult) (quizState == QuizState.CORRECT) else null
                    )
                    if (showResult && quizState == QuizState.INCORRECT) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Respuesta esperada: ${question.acceptedCommands.first()}",
                                modifier = Modifier.padding(12.dp),
                                color = GreenSuccess,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                usesOptions -> {
                    question.options.forEachIndexed { index, option ->
                        OptionCard(
                            text = option.text,
                            isSelected = selectedIndex == index,
                            isCorrect = option.isCorrect,
                            showResult = showResult,
                            onClick = { onSelectOption(index) }
                        )
                    }
                }
            }

            val correctAnswer = remember(question) {
                when {
                    usesOptions -> {
                        question.options.find { it.isCorrect }?.text?.let { "Respuesta correcta: $it" }
                    }
                    question.type == QuestionType.TYPE_COMMAND -> {
                        question.acceptedCommands.firstOrNull()?.let { "Comando correcto: $it" }
                    }
                    question.type == QuestionType.FILL_FLAG -> {
                        question.acceptedCommands.firstOrNull()?.let { "Bandera correcta: ${question.fillFlagPrefix}$it" }
                    }
                    else -> null
                }
            }
            AnimatedVisibility(
                visible = showResult,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    FeedbackCard(
                        isCorrect = quizState == QuizState.CORRECT,
                        explanation = question.explanation,
                        correctAnswer = correctAnswer
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OptionCard(
    text: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    showResult: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        showResult && isCorrect -> GreenSuccess
        showResult && isSelected && !isCorrect -> RedHeart
        isSelected -> LinuxPurpleLight
        else -> LinuxBorder
    }
    val bgColor = when {
        showResult && isCorrect -> GreenSuccess.copy(alpha = 0.15f)
        showResult && isSelected && !isCorrect -> Color(0xFF3D1F1F)
        isSelected -> LinuxPurple.copy(alpha = 0.15f)
        else -> LinuxCard
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(2.dp, borderColor, RoundedCornerShape(14.dp))
            .background(bgColor, RoundedCornerShape(14.dp))
            .clickable(enabled = !showResult, onClick = onClick)
            .padding(18.dp)
    ) {
        Text(text = text, fontSize = 16.sp, lineHeight = 22.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun FeedbackCard(isCorrect: Boolean, explanation: String, correctAnswer: String? = null) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isCorrect) GreenSuccess.copy(alpha = 0.15f) else Color(0xFF3D1F1F)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isCorrect) "¡Correcto! 🎉" else "Incorrecto 😔",
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) GreenSuccess else RedHeart,
                fontSize = 16.sp
            )
            if (!isCorrect && !correctAnswer.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = correctAnswer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GreenSuccess
                )
            }
            if (explanation.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = explanation,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ActionButtonBar(
    quizState: QuizState,
    canSubmit: Boolean,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    horizontalPad: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val isAnswered = quizState == QuizState.CORRECT || quizState == QuizState.INCORRECT
    val buttonColor by animateColorAsState(
        targetValue = when {
            quizState == QuizState.INCORRECT -> RedHeart
            quizState == QuizState.CORRECT -> GreenSuccess
            canSubmit -> LinuxPurple
            else -> LinuxBorder
        },
        animationSpec = tween(durationMillis = 300)
    )
    val buttonText = if (isAnswered) "CONTINUAR" else "VERIFICAR"
    val onClick = if (isAnswered) onNext else onSubmit
    val enabled = isAnswered || canSubmit

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(LinuxSurface)
            .padding(horizontal = horizontalPad, vertical = 20.dp)
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonColor,
                disabledContainerColor = LinuxBorder
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun CompletedContent(
    correctCount: Int,
    totalQuestions: Int,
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
    LaunchedEffect(earnedXp) {
        animatedXp.animateTo(earnedXp.toFloat(), animationSpec = tween(1200))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LinuxPurpleDark)
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🎉", fontSize = 72.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "¡Lección completada!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "$correctCount de $totalQuestions correctas",
            fontSize = 18.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "+${animatedXp.value.toInt()} XP",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        if (crownsAfter > crownsBefore) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("👑 ¡Nueva corona!", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        if (crownsAfter > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "👑".repeat(crownsAfter.coerceAtMost(ProgressRepository.MAX_CROWNS)),
                fontSize = 28.sp
            )
            Text(
                text = "Coronas: $crownsAfter / ${ProgressRepository.MAX_CROWNS}",
                color = Color.White.copy(0.8f),
                fontSize = 14.sp
            )
        }

        if (newAchievements.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            newAchievements.forEach { id ->
                Text(
                    text = "🏅 Logro: ${getAchievementTitle(id)}",
                    color = Color(0xFFFFD700),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (nextLessonId != null && isNextLessonUnlocked()) {
            Button(
                onClick = { onNextLesson(nextLessonId) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("SIGUIENTE LECCIÓN", color = LinuxPurple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedButton(
            onClick = onExit,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("VOLVER AL INICIO", color = Color.White)
        }
    }
}

@Composable
private fun NoHeartsContent(heartCountdownMs: Long, onExit: () -> Unit) {
    val countdown = formatHeartCountdown(heartCountdownMs)
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "💔", fontSize = 72.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "¡Sin vidas!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = RedHeart
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Recuperas 1 vida cada ${ProgressRepository.HEART_REGEN_HOURS} horas. La siguiente estará lista en:",
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = countdown, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = LinuxPurple)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
            Text("VOLVER AL INICIO")
        }
    }
}
