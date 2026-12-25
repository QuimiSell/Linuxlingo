package com.linuxlingo.app.data

import com.linuxlingo.app.engine.terminal.VirtualDirectory
import com.linuxlingo.app.engine.terminal.VirtualFile
import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine

/**
 * High-level simulator bridge used by quizzes and exercises.
 * Backed by the realistic VirtualLinuxEngine.
 */
class TerminalSimulator(initialContext: String = "") {

    private val engine = VirtualLinuxEngine()

    init {
        if (initialContext.isNotBlank()) {
            applyContext(initialContext)
        }
    }

    private fun applyContext(context: String) {
        context.split(";").forEach { part ->
            val trimmed = part.trim()
            when {
                trimmed.startsWith("file:") -> {
                    val spec = trimmed.removePrefix("file:").split("=", limit = 2)
                    if (spec.size == 2) {
                        val path = spec[0]
                        val content = spec[1].replace("\\n", "\n")
                        val parentPath = if (path.contains("/")) path.substringBeforeLast("/") else "/home/usuario"
                        val fileName = if (path.contains("/")) path.substringAfterLast("/") else path

                        val parentDir = (engine.fs.findNode(parentPath) as? VirtualDirectory)
                            ?: engine.fs.mkdirPath(parentPath)
                        engine.fs.touch(parentDir, fileName, content)
                    }
                }
                trimmed.startsWith("dir:") -> {
                    val dirPath = trimmed.removePrefix("dir:")
                    engine.fs.mkdirPath(dirPath)
                }
            }
        }
    }

    fun execute(command: String): String =
        // Las lecciones reconocen por "bash:" lo que el simulador no sabe ejecutar, vaya o no con sudo
        engine.execute(command).replaceFirst(UNKNOWN_WITH_SUDO, "bash: ")

    /** Crea en la carpeta personal los archivos y las cuentas de los que habla el ejercicio. */
    private fun prepareOperands(command: String) {
        val words = command.split(" ").filter { it.isNotBlank() && it != "sudo" }
        val name = words.firstOrNull() ?: return
        val home = engine.fs.mkdirPath("/home/usuario")
        fun create(file: String) {
            if ('/' !in file && engine.fs.findNode(file, home) == null) engine.fs.touch(home, file, "contenido de ejemplo\n")
        }
        if ("<" in words || name in setOf("cat", "grep", "sort", "head", "tail", "wc")) {
            words.drop(1).filter { FILE_NAME.matches(it) }.forEach { create(it) }
        }
        if (name !in setOf("gzip", "gunzip", "stat", "chown", "chgrp")) return
        val operands = words.drop(1).filter { !it.startsWith("-") }
        val files = if (name.startsWith("ch")) operands.drop(1) else operands
        if (name.startsWith("ch")) operands.firstOrNull()?.let { spec ->
            val user = if (name == "chgrp") "" else spec.substringBefore(":")
            val group = if (name == "chgrp") spec else spec.substringAfter(":", "")
            if (user.isNotEmpty()) addAccount("/etc/passwd", user, "1001:1001::/home/$user:/bin/bash")
            if (group.isNotEmpty()) addAccount("/etc/group", group, "1001:")
        }
        files.forEach { create(it) }
    }

    private fun addAccount(path: String, name: String, fields: String) {
        val file = engine.fs.findNode(path) as? VirtualFile ?: return
        if (file.content.lines().none { it.startsWith("$name:") }) file.append("$name:x:$fields\n")
    }

    companion object {
        private val UNKNOWN_WITH_SUDO = Regex("^sudo: (?=\\S+: orden no encontrada)")

        private val FILE_NAME = Regex("[\\w-]+\\.[a-z0-9]{1,5}")

        fun runCommand(command: String, context: String = ""): String {
            return TerminalSimulator(context).execute(command)
        }

        /**
         * Muestra el resultado de una respuesta aceptada. Algunos ejercicios admiten el comando sin 'sudo'
         * porque preguntan por la sintaxis: ahí se ejecuta con permisos, para no dar por buena una respuesta que falla.
         */
        fun runAccepted(command: String, context: String = ""): String {
            fun simulator() = TerminalSimulator(context).also { it.prepareOperands(command) }
            val simulator = simulator()
            val output = simulator.execute(command)
            return if (simulator.engine.lackedPrivileges && !command.startsWith("sudo ")) simulator().execute("sudo $command") else output
        }
    }
}
