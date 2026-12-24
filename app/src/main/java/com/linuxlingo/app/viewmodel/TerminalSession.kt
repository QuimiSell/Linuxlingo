package com.linuxlingo.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.linuxlingo.app.data.DailyIncident
import com.linuxlingo.app.data.IncidentReport
import com.linuxlingo.app.data.SysAdminMission
import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import com.linuxlingo.app.ui.theme.TerminalThemeType

data class TerminalHistoryEntry(
    val prompt: String,
    val command: String,
    val output: String,
    val isError: Boolean = false
)

/** Guardia en curso: qué avería es y cómo va el jugador. */
class ActiveIncident(
    val incident: DailyIncident,
    /** Toma de grabación: la app teclea la solución y no se guarda progreso. */
    val recording: Boolean = false,
    private val startedAtMs: Long = System.currentTimeMillis()
) {
    /** Siguiente paso de la solución que se tecleará al grabar. */
    var nextStep = 0
    var commands by mutableIntStateOf(0)
    var hintsUsed by mutableIntStateOf(0)

    fun report(engine: VirtualLinuxEngine) = IncidentReport.of(
        date = incident.date,
        seconds = ((System.currentTimeMillis() - startedAtMs) / 1000).coerceAtLeast(0),
        commands = commands,
        hints = hintsUsed,
        collateral = incident.collateral(engine)
    )
}

/** Estado de la consola virtual: máquina, historial visible, tema y misión en curso. */
class TerminalSession {
    val engine = VirtualLinuxEngine()
    val history = mutableStateListOf(WELCOME)
    var theme by mutableStateOf(TerminalThemeType.CYBERPUNK)
    var selectedTab by mutableIntStateOf(TAB_CONSOLE)
    var activeMission by mutableStateOf<SysAdminMission?>(null)
    var activeIncident by mutableStateOf<ActiveIncident?>(null)

    fun startIncident(incident: DailyIncident, recording: Boolean = false) {
        engine.reset()
        incident.setup(engine)
        activeMission = null
        activeIncident = ActiveIncident(incident, recording)
        selectedTab = TAB_CONSOLE
        history.clear()
        history.add(
            TerminalHistoryEntry(
                prompt = "[guardia]",
                command = incident.title,
                output = if (recording) incident.symptom
                else "${incident.symptom}\n\nEncuentra la causa, arréglala y cierra el incidente. Escribe 'help' si no sabes por dónde empezar."
            )
        )
    }

    fun reset() {
        engine.reset()
        activeMission = null
        activeIncident = null
        history.clear()
        history.add(WELCOME)
    }

    companion object {
        const val TAB_CONSOLE = 0
        const val TAB_MISSIONS = 1

        private val WELCOME = TerminalHistoryEntry(
            prompt = "usuario@linuxsellq:~$",
            command = "uname -a",
            output = "Linux linuxsellq 6.6.137-amd64 #1 SMP Debian x86_64 GNU/Linux\n" +
                "Escribe 'help' para ver comandos o 'man <cmd>' para manuales."
        )
    }
}
