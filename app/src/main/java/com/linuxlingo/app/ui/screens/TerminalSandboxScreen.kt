package com.linuxlingo.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.CustomLesson
import com.linuxlingo.app.data.DailyIncident
import com.linuxlingo.app.data.DailyIncidents
import com.linuxlingo.app.data.IncidentAttempt
import com.linuxlingo.app.data.IncidentReport
import com.linuxlingo.app.data.ProgressRules
import com.linuxlingo.app.data.SysAdminMission
import com.linuxlingo.app.data.SysAdminMissions
import com.linuxlingo.app.data.TypingSpeed
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.ui.components.IconTile
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.missionIcon
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalThemeType
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo
import com.linuxlingo.app.viewmodel.RecordingTake
import com.linuxlingo.app.viewmodel.TerminalHistoryEntry
import com.linuxlingo.app.viewmodel.TerminalSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalSandboxScreen(
    session: TerminalSession,
    progress: UserProgress,
    onCompleteMission: (missionId: String, xpReward: Int) -> Unit,
    onCompleteIncident: (IncidentReport) -> Unit,
    onAttemptChange: (IncidentAttempt) -> Unit,
    onSaveLesson: (CustomLesson) -> Unit,
    onDeleteLesson: (String) -> Unit,
    onTypingSpeedChange: (TypingSpeed) -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val engine = session.engine
    val history = session.history
    val currentTheme = session.theme
    val activeMission = session.activeMission
    val activeIncident = session.activeIncident
    val activeTake = session.activeTake
    val recording = activeTake != null
    var isTyping by remember { mutableStateOf(false) }

    var inputCommand by remember { mutableStateOf("") }
    var historyIndex by remember { mutableIntStateOf(-1) }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    var showThemeMenu by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showMissionSuccessDialog by remember { mutableStateOf<SysAdminMission?>(null) }
    var missionXp by remember { mutableIntStateOf(0) }
    var showMissionHintDialog by remember { mutableStateOf(false) }
    var showIncidentHints by remember { mutableStateOf(false) }
    var incidentResult by remember { mutableStateOf<IncidentResult?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)

    LaunchedEffect(imeBottom, history.size) {
        if (history.isNotEmpty()) {
            listState.animateScrollToItem(history.size - 1)
        }
    }

    fun executeCurrentCommand() {
        val trimmed = inputCommand.trim()
        if (trimmed.isEmpty()) return

        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

        val prompt = engine.getPrompt()
        val output = engine.execute(trimmed)
        activeIncident?.let {
            it.commands++
            if (!it.isRepeat) onAttemptChange(it.attempt)
        }

        if (output == "\u001B[CLEAR]") {
            history.clear()
        } else {
            history.add(
                TerminalHistoryEntry(
                    prompt = prompt,
                    command = trimmed,
                    output = output,
                    isError = engine.lastCommandFailed || output.contains("orden no encontrada") || output.contains("No existe") || output.contains("Error")
                )
            )
        }

        inputCommand = ""
        historyIndex = -1
        suggestions = emptyList()

        scope.launch {
            if (history.isNotEmpty()) {
                listState.animateScrollToItem(history.size - 1)
            }
        }
    }

    fun startMission(mission: SysAdminMission) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        session.startMission(mission)
        history.add(
            TerminalHistoryEntry(
                prompt = "[incidente]",
                command = mission.title,
                output = "${mission.scenario}\n\nObjetivo: ${mission.objective}\n\nUsa 'help', 'ls', 'cat', 'ps aux' para investigar."
            )
        )
    }

    fun closeIncident() {
        val active = activeIncident ?: return
        val incident = active.incident
        if (incident.isResolved(engine)) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val report = active.report(engine)
            incidentResult = IncidentResult(incident, report, isRepeat = active.isRepeat)
            session.forgetAttempt()
            if (!active.isRepeat) onCompleteIncident(report)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            history.add(
                TerminalHistoryEntry(
                    prompt = "[guardia]",
                    command = "cerrar incidente",
                    output = if (engine.isServiceUp(incident.service)) "Todavía no: el servidor sigue sufriendo. Mira el panel de arriba."
                    else "Todavía no: el servicio ${incident.service} sigue caído.",
                    isError = true
                )
            )
        }
    }

    /** Teclea el siguiente comando de la toma a ritmo humano y lo ejecuta. Tras el último, tocar no hace nada. */
    fun playNextStep() {
        val take = activeTake ?: return
        if (isTyping) return
        val command = take.steps.getOrNull(take.nextStep) ?: return
        val speed = progress.typingSpeed
        isTyping = true
        scope.launch {
            try {
                inputCommand = ""
                for (char in command) {
                    if (session.activeTake !== take) return@launch
                    inputCommand += char
                    delay(speed.delayAfter(char))
                }
                delay(speed.beforeEnterMs)
                if (session.activeTake === take) {
                    take.nextStep++
                    executeCurrentCommand()
                }
            } finally {
                isTyping = false
            }
        }
    }

    fun verifyMissionResolution() {
        val mission = activeMission ?: return
        if (mission.isResolved(engine)) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            missionXp = ProgressRules.missionXp(mission.xpReward, firstTime = mission.id !in progress.completedMissions)
            showMissionSuccessDialog = mission
            onCompleteMission(mission.id, mission.xpReward)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            history.add(
                TerminalHistoryEntry(
                    prompt = "system@verificador:~$",
                    command = "check-status",
                    output = "El incidente sigue abierto. Revisa el objetivo:\n${mission.objective}",
                    isError = true
                )
            )
            scope.launch {
                listState.animateScrollToItem(history.size - 1)
            }
        }
    }

    fun startTake(take: RecordingTake) {
        inputCommand = ""
        suggestions = emptyList()
        keyboardController?.hide()
        session.startTake(take)
    }

    fun exitTake() {
        inputCommand = ""
        session.endTake()
    }

    if (recording) CleanFrame()
    BackHandler(enabled = recording) { exitTake() }

    ResponsiveContainer(
        windowInfo = windowInfo,
        // Sin barra de estado, la cámara frontal taparía la primera línea
        modifier = if (recording) modifier.background(currentTheme.background).displayCutoutPadding() else modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(currentTheme.background)
        ) {
            // Al grabar solo quedan el servidor y la consola
            if (!recording) TerminalTopBar(
                currentTheme = currentTheme,
                selectedTab = session.selectedTab,
                onSelectTab = { session.selectedTab = it },
                onToggleTheme = { showThemeMenu = true },
                onHelp = { showHelpDialog = true },
                onReset = { showResetConfirm = true },
                showThemeMenu = showThemeMenu,
                onDismissThemeMenu = { showThemeMenu = false },
                onSelectTheme = {
                    session.theme = it
                    showThemeMenu = false
                }
            )

            if (session.selectedTab == TerminalSession.TAB_MISSIONS) {
                // Missions List Tab
                val today = LocalDate.now()
                MissionsListScreen(
                    incident = remember(today) { DailyIncidents.forDate(today) },
                    incidentRank = progress.lastIncidentRank.takeIf { progress.lastIncidentDate == today.toString() },
                    isIncidentActive = activeIncident?.incident?.date == today,
                    onStartIncident = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        inputCommand = ""
                        session.startIncident(it, progress.incidentAttempt, isRepeat = progress.lastIncidentDate == today.toString())
                        session.activeIncident?.let { active -> if (!active.isRepeat) onAttemptChange(active.attempt) }
                    },
                    recordingCard = {
                        RecordingCard(
                            theme = currentTheme,
                            lessons = progress.customLessons,
                            speed = progress.typingSpeed,
                            expanded = session.lessonsExpanded,
                            onExpandedChange = { session.lessonsExpanded = it },
                            onRecord = { startTake(it) },
                            onSaveLesson = onSaveLesson,
                            onDeleteLesson = onDeleteLesson,
                            onSpeedChange = onTypingSpeedChange
                        )
                    },
                    missions = SysAdminMissions.allMissions,
                    completedIds = progress.completedMissions,
                    activeMission = activeMission,
                    currentTheme = currentTheme,
                    onStartMission = { startMission(it) },
                    onResumeMission = { session.selectedTab = TerminalSession.TAB_CONSOLE }
                )
            } else {
                // Sandbox / Terminal Tab
                if (activeMission != null) {
                    ActiveMissionBanner(
                        mission = activeMission,
                        currentTheme = currentTheme,
                        compact = imeBottom > 0,
                        onVerify = { verifyMissionResolution() },
                        onHint = { showMissionHintDialog = true },
                        onExitMission = { session.activeMission = null }
                    )
                }

                if (activeIncident != null) {
                    // Cada comando puede cambiar la máquina, que no es observable por sí misma
                    val vitals = remember(activeIncident, activeIncident.commands) { activeIncident.incident.vitals(engine) }
                    IncidentMonitor(
                        title = activeIncident.incident.title,
                        service = activeIncident.incident.service,
                        vitals = vitals,
                        compact = imeBottom > 0,
                        theme = currentTheme,
                        controls = IncidentControls(
                            onHint = { showIncidentHints = true },
                            onClose = { closeIncident() },
                            onExit = {
                                session.leaveIncident()
                                inputCommand = ""
                            }
                        )
                    )
                }

                activeTake?.incident?.let { incident ->
                    val vitals = remember(activeTake, activeTake.nextStep, history.size) { incident.vitals(engine) }
                    IncidentMonitor(incident.title, incident.service, vitals, compact = false, theme = currentTheme)
                }

                // Terminal Output Area (Tap to dismiss keyboard)
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            keyboardController?.hide()
                            if (recording) playNextStep()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    items(history) { entry ->
                        TerminalEntryView(entry = entry, theme = currentTheme, scale = if (recording) RECORDING_SCALE else 1f)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                if (recording) TakePrompt(
                    command = inputCommand,
                    theme = currentTheme,
                    onTap = { playNextStep() },
                    onRetake = { activeTake?.let { startTake(it.again()) } },
                    onExit = { exitTake() }
                )

                // Bottom Input & Controls Container with IME Padding
                if (!recording) Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(currentTheme.cardBackground)
                        .imePadding()
                ) {
                    // Autocomplete Suggestions Ribbon
                    AnimatedVisibility(
                        visible = suggestions.isNotEmpty(),
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(currentTheme.cardBackground)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            suggestions.forEach { suggestion ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(currentTheme.accentColor.copy(alpha = 0.2f))
                                        .border(1.dp, currentTheme.accentColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            val parts = inputCommand.split(Regex("\\s+")).toMutableList()
                                            if (inputCommand.endsWith(" ") || parts.isEmpty()) {
                                                inputCommand += suggestion
                                            } else {
                                                parts[parts.size - 1] = suggestion
                                                inputCommand = parts.joinToString(" ")
                                            }
                                            suggestions = emptyList()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = suggestion,
                                        color = currentTheme.accentColor,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Hacker Quick Action Toolbar
                    HackerToolbar(
                        theme = currentTheme,
                        onInsert = { text ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            inputCommand += text
                        },
                        onTab = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val comps = engine.getCompletions(inputCommand)
                            if (comps.size == 1) {
                                val single = comps.first()
                                val parts = inputCommand.split(Regex("\\s+")).toMutableList()
                                if (inputCommand.endsWith(" ") || parts.isEmpty()) {
                                    inputCommand += single
                                } else {
                                    parts[parts.size - 1] = single
                                    inputCommand = parts.joinToString(" ")
                                }
                                suggestions = emptyList()
                            } else {
                                suggestions = comps
                            }
                        },
                        onHistoryUp = {
                            val hist = engine.getHistory()
                            if (hist.isNotEmpty()) {
                                historyIndex = if (historyIndex == -1) hist.size - 1 else (historyIndex - 1).coerceAtLeast(0)
                                inputCommand = hist[historyIndex]
                            }
                        },
                        onHistoryDown = {
                            val hist = engine.getHistory()
                            if (historyIndex != -1) {
                                if (historyIndex < hist.size - 1) {
                                    historyIndex++
                                    inputCommand = hist[historyIndex]
                                } else {
                                    historyIndex = -1
                                    inputCommand = ""
                                }
                            }
                        },
                        onClear = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            history.clear()
                        }
                    )

                    // Input Prompt Bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(currentTheme.cardBackground)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = engine.getPrompt(),
                            color = currentTheme.promptColor,
                            fontFamily = JetBrainsMono,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))

                        BasicTextField(
                            value = inputCommand,
                            onValueChange = {
                                inputCommand = it
                                if (suggestions.isNotEmpty()) suggestions = emptyList()
                            },
                            textStyle = TextStyle(
                                color = currentTheme.textColor,
                                fontFamily = JetBrainsMono,
                                fontSize = 14.sp
                            ),
                            cursorBrush = SolidColor(currentTheme.accentColor),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { executeCurrentCommand() }),
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester)
                        )

                        IconButton(
                            onClick = { executeCurrentCommand() },
                            enabled = inputCommand.isNotBlank(),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = "Ejecutar",
                                tint = if (inputCommand.isNotBlank()) currentTheme.accentColor else currentTheme.textColor.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }

    // Help Dialog
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Cómo usar la terminal", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Es una máquina Linux simulada: puedes crear, editar y borrar sin riesgo.",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Comandos para empezar", fontWeight = FontWeight.Bold)
                    Text("• ls -la, cd, pwd, cat, head -n 5, tail -n 5\n• grep -i 'patrón', wc -l, wc -w\n• ps aux, top, kill -9 <PID>\n• chmod 755, chmod +x, chown\n• man <cmd> o tldr <cmd>\n• ping, curl, df -h, free -m, uname -a\n• Tuberías: cat /etc/passwd | grep usuario\n• Redirección: echo 'hola' > archivo.txt", fontSize = 13.sp, fontFamily = JetBrainsMono)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("La tecla Tab de la barra inferior autocompleta comandos y rutas.", fontSize = 13.sp, color = currentTheme.accentColor)
                }
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text("Entendido")
                }
            }
        )
    }

    // Reset Machine Confirmation
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("¿Reiniciar la máquina?", fontWeight = FontWeight.Bold) },
            text = { Text("Se perderán los archivos que hayas creado y la misión en curso.") },
            confirmButton = {
                Button(
                    onClick = {
                        session.reset()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedHeart)
                ) {
                    Text("Reiniciar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Mission Success Dialog
    showMissionSuccessDialog?.let { mission ->
        AlertDialog(
            onDismissRequest = { showMissionSuccessDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Incidente resuelto", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(mission.title, fontWeight = FontWeight.Bold, color = currentTheme.accentColor, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(mission.solutionExplanation, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Recompensa", fontWeight = FontWeight.SemiBold)
                    Text("+$missionXp XP", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = GreenSuccess)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMissionSuccessDialog = null
                        session.activeMission = null
                        session.selectedTab = TerminalSession.TAB_MISSIONS
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess)
                ) {
                    Text("Continuar")
                }
            }
        )
    }

    if (showIncidentHints && activeIncident != null) {
        IncidentHintDialog(
            hints = activeIncident.incident.hints,
            used = activeIncident.hintsUsed,
            onNext = {
                activeIncident.hintsUsed++
                if (!activeIncident.isRepeat) onAttemptChange(activeIncident.attempt)
            },
            onDismiss = { showIncidentHints = false }
        )
    }

    incidentResult?.let { result ->
        IncidentReportDialog(result.incident, result.report, result.isRepeat, progress.lastIncidentRank) {
            incidentResult = null
            session.selectedTab = TerminalSession.TAB_MISSIONS
        }
    }

    // Mission Hint Dialog
    if (showMissionHintDialog && activeMission != null) {
        AlertDialog(
            onDismissRequest = { showMissionHintDialog = false },
            title = { Text("Pista", fontWeight = FontWeight.Bold) },
            text = { Text(activeMission.hint, fontSize = 15.sp) },
            confirmButton = {
                Button(onClick = { showMissionHintDialog = false }) {
                    Text("Volver a la terminal")
                }
            }
        )
    }
}

@Composable
private fun TerminalTopBar(
    currentTheme: TerminalThemeType,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onToggleTheme: () -> Unit,
    onHelp: () -> Unit,
    onReset: () -> Unit,
    showThemeMenu: Boolean,
    onDismissThemeMenu: () -> Unit,
    onSelectTheme: (TerminalThemeType) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(currentTheme.cardBackground)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Terminal",
                    color = currentTheme.textColor,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            Row {
                Box {
                    IconButton(onClick = onToggleTheme) {
                        Icon(Icons.Default.Palette, contentDescription = "Tema", tint = currentTheme.textColor)
                    }
                    DropdownMenu(
                        expanded = showThemeMenu,
                        onDismissRequest = onDismissThemeMenu,
                        modifier = Modifier.background(currentTheme.cardBackground)
                    ) {
                        TerminalThemeType.values().forEach { theme ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(theme.promptColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(theme.displayName, color = Color.White)
                                    }
                                },
                                onClick = { onSelectTheme(theme) }
                            )
                        }
                    }
                }

                IconButton(onClick = onHelp) {
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Ayuda", tint = currentTheme.textColor)
                }

                IconButton(onClick = onReset) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = currentTheme.textColor)
                }
            }
        }

        // Tab Selector (Terminal Libre vs Incidentes CTF)
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = currentTheme.cardBackground,
            contentColor = currentTheme.accentColor,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = currentTheme.accentColor
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { onSelectTab(0) },
                text = {
                    Text(
                        "Consola",
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 0) currentTheme.accentColor else currentTheme.textColor.copy(alpha = 0.7f)
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                text = {
                    Text(
                        "Misiones",
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 1) currentTheme.accentColor else currentTheme.textColor.copy(alpha = 0.7f)
                    )
                }
            )
        }
    }
}

@Composable
private fun ActiveMissionBanner(
    mission: SysAdminMission,
    currentTheme: TerminalThemeType,
    compact: Boolean,
    onVerify: () -> Unit,
    onHint: () -> Unit,
    onExitMission: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = currentTheme.cardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(missionIcon(mission.id), null, tint = currentTheme.accentColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(mission.title, fontWeight = FontWeight.Bold, color = currentTheme.accentColor, fontSize = 15.sp)
                }
                TextButton(onClick = onExitMission) {
                    Text("Salir", color = currentTheme.textColor)
                }
            }
            // Con el teclado abierto se cede el espacio a la salida de la consola
            if (!compact) Text(mission.objective, fontSize = 13.sp, color = currentTheme.textColor, modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onHint,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = currentTheme.textColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pista", fontSize = 13.sp)
                }

                Button(
                    onClick = onVerify,
                    modifier = Modifier.weight(1.5f),
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.accentColor, contentColor = currentTheme.onAccent),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verificar", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun TerminalEntryView(entry: TerminalHistoryEntry, theme: TerminalThemeType, scale: Float) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = theme.promptColor, fontWeight = FontWeight.Bold)) { append("${entry.prompt} ") }
                append(entry.command)
            },
            color = theme.textColor,
            fontFamily = JetBrainsMono,
            fontSize = 13.sp * scale,
            lineHeight = 19.sp * scale
        )
        if (entry.output.isNotEmpty()) {
            Text(
                text = entry.output,
                color = if (entry.isError) theme.errorColor else theme.textColor.copy(alpha = 0.9f),
                fontFamily = JetBrainsMono,
                fontSize = 12.5.sp * scale,
                lineHeight = 18.sp * scale,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun HackerToolbar(
    theme: TerminalThemeType,
    onInsert: (String) -> Unit,
    onTab: () -> Unit,
    onHistoryUp: () -> Unit,
    onHistoryDown: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.cardBackground.copy(alpha = 0.85f))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ToolbarKey("Tab", theme.accentColor) { onTab() }
        ToolbarKey("|", theme.promptColor) { onInsert(" | ") }
        ToolbarKey("/", theme.textColor) { onInsert("/") }
        ToolbarKey("-", theme.textColor) { onInsert("-") }
        ToolbarKey("~", theme.textColor) { onInsert("~") }
        ToolbarKey("..", theme.textColor) { onInsert("..") }
        ToolbarKey(">", theme.promptColor) { onInsert(" > ") }
        ToolbarKey(">>", theme.promptColor) { onInsert(" >> ") }
        ToolbarKey("sudo", theme.accentColor) { onInsert("sudo ") }
        ToolbarKey("grep", theme.accentColor) { onInsert("grep ") }
        ToolbarKey("↑", theme.textColor) { onHistoryUp() }
        ToolbarKey("↓", theme.textColor) { onHistoryDown() }
        ToolbarKey("cls", theme.errorColor) { onClear() }
    }
}

@Composable
private fun ToolbarKey(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.13f))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontFamily = JetBrainsMono,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private data class IncidentResult(val incident: DailyIncident, val report: IncidentReport, val isRepeat: Boolean)

private const val RECORDING_SCALE = 1.35f

@Composable
private fun MissionsListScreen(
    incident: DailyIncident,
    incidentRank: String?,
    isIncidentActive: Boolean,
    onStartIncident: (DailyIncident) -> Unit,
    recordingCard: @Composable () -> Unit,
    missions: List<SysAdminMission>,
    completedIds: Set<String>,
    activeMission: SysAdminMission?,
    currentTheme: TerminalThemeType,
    onStartMission: (SysAdminMission) -> Unit,
    onResumeMission: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "daily_incident") {
            DailyIncidentCard(
                incident = incident,
                solvedRank = incidentRank,
                isActive = isIncidentActive,
                theme = currentTheme,
                onStart = { onStartIncident(incident) },
                onResume = onResumeMission
            )
        }
        item(key = "recording") { recordingCard() }
        item {
            Text(
                "Un servidor falla y te toca a ti. Investiga con la terminal, arréglalo y verifica.",
                style = MaterialTheme.typography.bodyMedium,
                color = currentTheme.textColor.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        items(missions, key = { it.id }) { mission ->
            val isCompleted = mission.id in completedIds
            val isActive = activeMission?.id == mission.id

            Panel(
                Modifier.fillMaxWidth(),
                color = currentTheme.cardBackground,
                border = if (isActive) currentTheme.accentColor else null
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconTile(
                        if (isCompleted) Icons.Default.CheckCircle else missionIcon(mission.id),
                        if (isCompleted) GreenSuccess else currentTheme.accentColor
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(mission.title, style = MaterialTheme.typography.titleMedium, color = currentTheme.textColor)
                        Text(
                            "${mission.difficulty} · " + if (isCompleted) "Resuelta" else "+${mission.xpReward} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCompleted) GreenSuccess else currentTheme.textColor.copy(alpha = 0.7f)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(mission.scenario, style = MaterialTheme.typography.bodyMedium, color = currentTheme.textColor.copy(alpha = 0.85f))
                Spacer(Modifier.height(16.dp))
                KeyButton(
                    text = when {
                        isActive -> "Continuar misión"
                        isCompleted -> "Repetir"
                        else -> "Investigar"
                    },
                    // Reabrir la misión en curso no debe borrar lo ya investigado
                    onClick = { if (isActive) onResumeMission() else onStartMission(mission) },
                    modifier = Modifier.fillMaxWidth(),
                    tone = if (isCompleted && !isActive) KeyTone.Neutral else KeyTone.Primary
                )
            }
        }
    }
}
