package com.linuxlingo.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.linuxlingo.app.data.CustomLesson
import com.linuxlingo.app.data.DailyIncident
import com.linuxlingo.app.data.IncidentAttempt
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
    /** Repetir uno ya resuelto no da XP ni cambia el rango del día. */
    val isRepeat: Boolean = false,
    from: IncidentAttempt = IncidentAttempt(incident.date.toString(), System.currentTimeMillis())
) {
    private val startedAtMs = from.startedAtMs
    var commands by mutableIntStateOf(from.commands)
    var hintsUsed by mutableIntStateOf(from.hints)

    val attempt: IncidentAttempt
        get() = IncidentAttempt(incident.date.toString(), startedAtMs, commands, hintsUsed)

    fun report(engine: VirtualLinuxEngine) = IncidentReport.of(
        date = incident.date,
        seconds = ((System.currentTimeMillis() - startedAtMs) / 1000).coerceAtLeast(0),
        commands = commands,
        hints = hintsUsed,
        collateral = incident.collateral(engine)
    )
}

/** Toma de grabación: la app teclea [steps]. No tiene rango ni XP, y al terminar deja la consola como está. */
class RecordingTake(val title: String, val steps: List<String>, val incident: DailyIncident? = null) {
    /** Siguiente paso que se tecleará; también cuántos van. */
    var nextStep by mutableIntStateOf(0)

    constructor(incident: DailyIncident) : this(incident.title, incident.solution, incident)
    constructor(lesson: CustomLesson) : this(lesson.title, lesson.commands)

    /** La misma toma desde el principio. */
    fun again() = RecordingTake(title, steps, incident)
}

/** Estado de la consola virtual: máquina, historial visible, tema y misión en curso. */
class TerminalSession {
    val engine = VirtualLinuxEngine()
    val history = mutableStateListOf(WELCOME)
    var theme by mutableStateOf(TerminalThemeType.CYBERPUNK)
    var selectedTab by mutableIntStateOf(TAB_CONSOLE)

    /** La lista de lecciones sigue abierta al volver de una toma. */
    var lessonsExpanded by mutableStateOf(false)
    var activeMission by mutableStateOf<SysAdminMission?>(null)
    var activeIncident by mutableStateOf<ActiveIncident?>(null)
        private set
    var activeTake by mutableStateOf<RecordingTake?>(null)
        private set

    /** Último intento del día, aunque se haya salido de la guardia. */
    private var lastAttempt: IncidentAttempt? = null

    /**
     * Toma la guardia con la máquina averiada de nuevo. Si ese día ya hubo un intento, aquí o en [saved],
     * siguen contando sus pistas, sus comandos y su tiempo.
     */
    fun startIncident(incident: DailyIncident, saved: IncidentAttempt? = null, isRepeat: Boolean = false) {
        val previous = listOfNotNull(activeIncident?.takeIf { !it.isRepeat }?.attempt, lastAttempt, saved)
            .firstOrNull { !isRepeat && it.date == incident.date.toString() }
        clearActivity()
        incident.setup(engine)
        val active = if (previous != null) ActiveIncident(incident, from = previous) else ActiveIncident(incident, isRepeat)
        if (!isRepeat) lastAttempt = active.attempt
        activeIncident = active
        selectedTab = TAB_CONSOLE
        history.add(
            TerminalHistoryEntry(
                prompt = "[guardia]",
                command = incident.title,
                output = "${incident.symptom}\n\nEncuentra la causa, arréglala y cierra el incidente. Escribe 'help' si no sabes por dónde empezar."
            )
        )
    }

    /** Sale de la guardia sin olvidar cómo iba el intento. */
    fun leaveIncident() {
        activeIncident?.takeIf { !it.isRepeat }?.let { lastAttempt = it.attempt }
        activeIncident = null
    }

    fun forgetAttempt() {
        activeIncident = null
        lastAttempt = null
    }

    /** Cada toma empieza en una máquina recién encendida, sin rastro de lo anterior. */
    fun startTake(take: RecordingTake) {
        clearActivity()
        if (take.incident != null) take.incident.setup(engine) else engine.reset()
        activeTake = take
        selectedTab = TAB_CONSOLE
        history.add(
            if (take.incident != null) TerminalHistoryEntry("[guardia]", take.title, take.incident.symptom)
            else TerminalHistoryEntry("#", take.title, "")
        )
    }

    /** Vuelve a la lista de lecciones con la máquina limpia. */
    fun endTake() {
        reset()
        selectedTab = TAB_MISSIONS
    }

    private fun clearActivity() {
        leaveIncident()
        activeMission = null
        activeTake = null
        history.clear()
    }

    fun startMission(mission: SysAdminMission) {
        clearActivity()
        engine.reset()
        mission.setup(engine)
        activeMission = mission
        selectedTab = TAB_CONSOLE
    }

    fun reset() {
        clearActivity()
        engine.reset()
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
