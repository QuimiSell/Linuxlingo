package com.linuxlingo.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.SysAdminMission
import com.linuxlingo.app.data.SysAdminMissions
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.theme.TerminalThemeType
import com.linuxlingo.app.ui.util.WindowInfo
import kotlinx.coroutines.launch

data class TerminalHistoryEntry(
    val prompt: String,
    val command: String,
    val output: String,
    val isError: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalSandboxScreen(
    progress: UserProgress,
    onCompleteMission: (missionId: String, xpReward: Int) -> Unit,
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val engine = remember { VirtualLinuxEngine() }

    var currentTheme by remember { mutableStateOf(TerminalThemeType.CYBERPUNK) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sandbox, 1 = Misiones
    var activeMission by remember { mutableStateOf<SysAdminMission?>(null) }

    val history = remember {
        mutableStateListOf(
            TerminalHistoryEntry(
                prompt = "system@linuxlingo:~$",
                command = "uname -a",
                output = "Linux linuxlingo 6.6.137-amd64 #1 SMP Debian x86_64 GNU/Linux\nEscribe 'help' para ver comandos o 'man <cmd>' para manuales."
            )
        )
    }

    var inputCommand by remember { mutableStateOf("") }
    var historyIndex by remember { mutableIntStateOf(-1) }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    var showThemeMenu by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showMissionSuccessDialog by remember { mutableStateOf<SysAdminMission?>(null) }
    var showMissionHintDialog by remember { mutableStateOf(false) }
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

        if (output == "\u001B[CLEAR]") {
            history.clear()
        } else {
            history.add(
                TerminalHistoryEntry(
                    prompt = prompt,
                    command = trimmed,
                    output = output,
                    isError = output.contains("orden no encontrada") || output.contains("No existe") || output.contains("Error")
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
        engine.reset()
        mission.setup(engine)
        activeMission = mission
        selectedTab = 0 // Switch to terminal
        history.clear()
        history.add(
            TerminalHistoryEntry(
                prompt = "🚨 [INCIDENTE ACTIVO]",
                command = mission.title,
                output = "ESCENARIO:\n${mission.scenario}\n\nOBJETIVO:\n${mission.objective}\n\n💡 Usa 'help', 'ls', 'cat', 'ps aux' para investigar."
            )
        )
    }

    fun verifyMissionResolution() {
        val mission = activeMission ?: return
        if (mission.isResolved(engine)) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            showMissionSuccessDialog = mission
            onCompleteMission(mission.id, mission.xpReward)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            history.add(
                TerminalHistoryEntry(
                    prompt = "system@verificador:~$",
                    command = "check-status",
                    output = "❌ El incidente aún no está completamente resuelto. Revisa el objetivo:\n${mission.objective}",
                    isError = true
                )
            )
            scope.launch {
                listState.animateScrollToItem(history.size - 1)
            }
        }
    }

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(currentTheme.background)
        ) {
            // Top App Bar
            TerminalTopBar(
                currentTheme = currentTheme,
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                onToggleTheme = { showThemeMenu = true },
                onHelp = { showHelpDialog = true },
                onReset = { showResetConfirm = true },
                showThemeMenu = showThemeMenu,
                onDismissThemeMenu = { showThemeMenu = false },
                onSelectTheme = {
                    currentTheme = it
                    showThemeMenu = false
                }
            )

            if (selectedTab == 1) {
                // Missions List Tab
                MissionsListScreen(
                    missions = SysAdminMissions.allMissions,
                    completedIds = progress.completedMissions,
                    activeMission = activeMission,
                    currentTheme = currentTheme,
                    onStartMission = { startMission(it) }
                )
            } else {
                // Sandbox / Terminal Tab
                if (activeMission != null) {
                    ActiveMissionBanner(
                        mission = activeMission!!,
                        currentTheme = currentTheme,
                        onVerify = { verifyMissionResolution() },
                        onHint = { showMissionHintDialog = true },
                        onExitMission = { activeMission = null }
                    )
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
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    items(history) { entry ->
                        TerminalEntryView(entry = entry, theme = currentTheme)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                // Bottom Input & Controls Container with IME Padding
                Column(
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
                                        fontFamily = FontFamily.Monospace,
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
                        },
                        onHideKeyboard = {
                            keyboardController?.hide()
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
                            fontFamily = FontFamily.Monospace,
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
                                fontFamily = FontFamily.Monospace,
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
                                tint = if (inputCommand.isNotBlank()) currentTheme.accentColor else Color.Gray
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
            title = { Text("Terminal LinuxLingo 🐧", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Bienvenido a tu terminal interactiva con sistema de archivos real y tuberías (pipes).",
                        fontSize = 14.sp,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("💡 Comandos destacados:", fontWeight = FontWeight.Bold)
                    Text("• ls -la, cd, pwd, cat, head -n 5, tail -n 5\n• grep -i 'patrón', wc -l, wc -w\n• ps aux, top, kill -9 <PID>\n• chmod 755, chmod +x, chown\n• man <cmd> o tldr <cmd>\n• ping, curl, df -h, free -m, uname -a\n• Tuberías: cat /etc/passwd | grep usuario\n• Redirección: echo 'hola' > archivo.txt", fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("⚡ Truco: Usa el botón 'Tab ⇥' en la barra inferior para autocompletar comandos y rutas.", fontSize = 13.sp, color = currentTheme.accentColor)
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
            title = { Text("¿Reiniciar Sistema Virtual?", fontWeight = FontWeight.Bold) },
            text = { Text("Se restaurará el sistema de archivos (/home/usuario, /var/log, /etc) y la tabla de procesos a su estado inicial de fábrica.") },
            confirmButton = {
                Button(
                    onClick = {
                        engine.reset()
                        history.clear()
                        history.add(
                            TerminalHistoryEntry(
                                prompt = "system@linuxlingo:~$",
                                command = "systemctl restart",
                                output = "Sistema reiniciado a estado de fábrica. Archivos y procesos reestablecidos."
                            )
                        )
                        activeMission = null
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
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
                    Text("🎉 ¡Misión Resuelta!", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(mission.title, fontWeight = FontWeight.Bold, color = currentTheme.accentColor, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(mission.solutionExplanation, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Recompensa obtenida:", fontWeight = FontWeight.SemiBold)
                    Text("+${mission.xpReward} XP 🔥", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMissionSuccessDialog = null
                        activeMission = null
                        selectedTab = 1 // Back to missions
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("Continuar")
                }
            }
        )
    }

    // Mission Hint Dialog
    if (showMissionHintDialog && activeMission != null) {
        AlertDialog(
            onDismissRequest = { showMissionHintDialog = false },
            title = { Text("💡 Pista de la Misión", fontWeight = FontWeight.Bold) },
            text = { Text(activeMission!!.hint, fontSize = 15.sp) },
            confirmButton = {
                Button(onClick = { showMissionHintDialog = false }) {
                    Text("Volver a la Terminal")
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
                Text("🐧", fontSize = 22.sp, modifier = Modifier.padding(end = 8.dp))
                Text(
                    text = "LinuxLingo Shell",
                    color = currentTheme.textColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Row {
                Box {
                    IconButton(onClick = onToggleTheme) {
                        Icon(Icons.Default.Palette, contentDescription = "Tema", tint = currentTheme.accentColor)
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
                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Ayuda", tint = currentTheme.promptColor)
                }

                IconButton(onClick = onReset) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = Color.LightGray)
                }
            }
        }

        // Tab Selector (Terminal Libre vs Incidentes CTF)
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = currentTheme.cardBackground,
            contentColor = currentTheme.accentColor,
            edgePadding = 12.dp,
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
                        "📟 Consola Libre",
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 0) currentTheme.accentColor else Color.Gray
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { onSelectTab(1) },
                text = {
                    Text(
                        "🚨 Misiones SysAdmin",
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 1) currentTheme.accentColor else Color.Gray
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(mission.emoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(mission.title, fontWeight = FontWeight.Bold, color = currentTheme.accentColor, fontSize = 15.sp)
                }
                TextButton(onClick = onExitMission) {
                    Text("Salir", color = Color.Gray, fontSize = 12.sp)
                }
            }
            Text(mission.objective, fontSize = 13.sp, color = currentTheme.textColor, modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onHint,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pista", fontSize = 13.sp)
                }

                Button(
                    onClick = onVerify,
                    modifier = Modifier.weight(1.5f),
                    colors = ButtonDefaults.buttonColors(containerColor = currentTheme.accentColor),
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
private fun TerminalEntryView(entry: TerminalHistoryEntry, theme: TerminalThemeType) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${entry.prompt} ",
                color = theme.promptColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = entry.command,
                color = theme.textColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            )
        }
        if (entry.output.isNotEmpty()) {
            Text(
                text = entry.output,
                color = if (entry.isError) theme.errorColor else theme.textColor.copy(alpha = 0.9f),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 2.dp, start = 4.dp)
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
    onClear: () -> Unit,
    onHideKeyboard: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.cardBackground.copy(alpha = 0.85f))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ToolbarKey("Tab ⇥", theme.accentColor) { onTab() }
        ToolbarKey("⌨ ✕", theme.textColor) { onHideKeyboard() }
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
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun MissionsListScreen(
    missions: List<SysAdminMission>,
    completedIds: Set<String>,
    activeMission: SysAdminMission?,
    currentTheme: TerminalThemeType,
    onStartMission: (SysAdminMission) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Misiones & Incidentes SysAdmin 🚨",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = currentTheme.textColor
            )
            Text(
                "Resuelve incidentes reales en servidores Linux. Investiga logs, mata procesos maliciosos y repara configuraciones usando la terminal.",
                fontSize = 13.sp,
                color = Color.LightGray,
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
        }

        items(missions) { mission ->
            val isCompleted = completedIds.contains(mission.id)
            val isActive = activeMission?.id == mission.id

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartMission(mission) },
                colors = CardDefaults.cardColors(containerColor = currentTheme.cardBackground),
                shape = RoundedCornerShape(16.dp),
                border = if (isActive) androidx.compose.foundation.BorderStroke(2.dp, currentTheme.accentColor) else null
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(mission.emoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(mission.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = currentTheme.textColor)
                                Text("${mission.category} • ${mission.difficulty}", fontSize = 12.sp, color = Color.Gray)
                            }
                        }

                        if (isCompleted) {
                            Text("✅ Resuelto", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        } else {
                            Text("+${mission.xpReward} XP", color = currentTheme.promptColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(mission.scenario, fontSize = 13.sp, color = Color.LightGray)

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onStartMission(mission) },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) currentTheme.accentColor else currentTheme.cardBackground.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.accentColor)
                    ) {
                        Text(
                            if (isActive) "CONTINUAR MISIÓN" else if (isCompleted) "REPETIR MISIÓN" else "INVESTIGAR INCIDENTE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
