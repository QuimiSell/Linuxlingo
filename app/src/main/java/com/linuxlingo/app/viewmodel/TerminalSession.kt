package com.linuxlingo.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.linuxlingo.app.data.SysAdminMission
import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import com.linuxlingo.app.ui.theme.TerminalThemeType

data class TerminalHistoryEntry(
    val prompt: String,
    val command: String,
    val output: String,
    val isError: Boolean = false
)

/** Estado de la consola virtual: máquina, historial visible, tema y misión en curso. */
class TerminalSession {
    val engine = VirtualLinuxEngine()
    val history = mutableStateListOf(WELCOME)
    var theme by mutableStateOf(TerminalThemeType.CYBERPUNK)
    var selectedTab by mutableIntStateOf(TAB_CONSOLE)
    var activeMission by mutableStateOf<SysAdminMission?>(null)

    fun reset() {
        engine.reset()
        activeMission = null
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
