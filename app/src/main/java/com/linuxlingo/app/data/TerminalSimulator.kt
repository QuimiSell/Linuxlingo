package com.linuxlingo.app.data

import com.linuxlingo.app.engine.terminal.VirtualDirectory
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

    fun execute(command: String): String {
        return engine.execute(command)
    }

    companion object {
        fun runCommand(command: String, context: String = ""): String {
            return TerminalSimulator(context).execute(command)
        }
    }
}
