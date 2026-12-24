package com.linuxlingo.app.data

import com.linuxlingo.app.data.QuestionBuilders.theory

/**
 * Engine that transforms raw curriculum lessons into bite-sized, highly engaging
 * step-by-step interactive learning journeys:
 * 1. Introduces bite-sized Theory Cards with syntax, real outputs, and Pro Tips.
 * 2. Converts command exercises into tactile Word Bank (Token Builder) blocks so learners
 *    and educators can assemble commands rapidly by tapping without mobile keyboard friction.
 * 3. Generates tactile quick-choice chips for FILL_FLAG exercises.
 */
object InteractiveLessonEngine {

    private val basicDistractors = listOf(
        "ls", "cd", "pwd", "cat", "grep", "chmod", "chown", "mkdir", "rmdir", "rm", "touch",
        "cp", "mv", "ln", "sudo", "ps", "kill", "find", "head", "tail", "wc", "less",
        "-la", "-lh", "-rf", "-p", "-v", "-i", "-n", "-a", "-r", "-c", "-f", "-l", "-s",
        "|", ">", ">>", "2>", "<", "755", "644", "600", "~", "..", "/", "/etc", "/var/log", "/tmp"
    )

    private val intermediateDistractors = listOf(
        "tee", "sort", "uniq", "awk", "sed", "nano", "vim", "useradd", "usermod",
        "groups", "tar", "gzip", "zip", "unzip", "-czvf", "-xzvf", "-cvf", "-xvf", "-C", "-s",
        "|", ">", ">>", "2>", "<", "-i", "-v", "-n", "-r", "-c"
    )

    private val advancedDistractors = listOf(
        "systemctl", "journalctl", "start", "stop", "restart", "status", "enable", "disable",
        "ufw", "iptables", "docker", "run", "ps", "images", "exec", "-it", "-d", "-p",
        "crontab", "-e", "-l", "logrotate", "ss", "-tlnp", "sudo"
    )

    private val expertDistractors = listOf(
        "ssh", "ssh-keygen", "scp", "-t", "ed25519", "rsa", "nmap", "setenforce", "getenforce",
        "kubectl", "get", "apply", "describe", "logs", "pods", "services", "deployments",
        "ansible", "ansible-playbook", "-m", "-i", "--check", "sudo"
    )

    private val singleLetterFlagPool = listOf(
        "a", "b", "c", "d", "e", "f", "h", "i", "k", "l", "m", "n", "p", "q", "r", "s", "t", "u", "v", "w", "x", "z",
        "A", "C", "H", "L", "R", "S", "V"
    )

    private val multiFlagPool = listOf(
        "rf", "la", "lh", "czf", "xvf", "cvf", "tvf", "-t", "-p", "-b", "-r", "-f", "-i", "-v", "-n"
    )

    private val keywordPool = listOf(
        "less", "more", "grep", "sort", "uniq", "touch", "which", "stat", "sudo", "null",
        "hosts", "status", "restart", "check", "client", "namespace", "cluster", "uptime",
        "nameserver", "keygen", "number", "daemon-reload", "bg", "fg", "tar", "zip",
        "|", ">", ">>", "<", "/"
    )

    private val specificTheories: Map<String, List<Question>> =
        TheoriesBasic.catalog +
        TheoriesBasicExtended.catalog +
        TheoriesIntermediate.catalog +
        TheoriesAdvanced.catalog +
        TheoriesExpert.catalog

    fun enhanceLesson(lesson: Lesson): Lesson {
        // Idempotent: if already enhanced with THEORY steps, return as-is
        if (lesson.questions.any { it.type == QuestionType.THEORY }) {
            return lesson
        }

        val enrichedQuestions = mutableListOf<Question>()
        val theoryCatalog = getTheoryForLesson(lesson)

        theoryCatalog.firstOrNull()?.let { introTheory ->
            enrichedQuestions.add(introTheory)
        }

        val questionList = lesson.questions
        val stepInterval = (questionList.size / (theoryCatalog.size.coerceAtLeast(1))).coerceIn(2, 4)
        var theoryIndex = 1

        questionList.forEachIndexed { index, question ->
            if (index > 0 && index % stepInterval == 0 && theoryIndex < theoryCatalog.size) {
                enrichedQuestions.add(theoryCatalog[theoryIndex])
                theoryIndex++
            }

            // Convert ALL command exercises (1..10 tokens) into tactile Token Builder blocks
            // so learners tap words in order instead of fighting the mobile keyboard.
            if (question.type == QuestionType.TYPE_COMMAND && question.acceptedCommands.isNotEmpty()) {
                val bestCmd = question.acceptedCommands.first()
                val tokens = tokenizeCommand(bestCmd)
                if (tokens.size in 1..10) {
                    val distractors = generateDistractors(tokens, lesson.id)
                    val allAccepted = (listOf(tokens.joinToString(" ")) + question.acceptedCommands).distinct()
                    enrichedQuestions.add(
                        question.copy(
                            type = QuestionType.ASSEMBLE_COMMAND,
                            acceptedCommands = allAccepted,
                            assembleTokens = tokens,
                            distractorTokens = distractors
                        )
                    )
                } else {
                    enrichedQuestions.add(question)
                }
            } else {
                enrichedQuestions.add(question)
            }
        }

        return lesson.copy(questions = enrichedQuestions)
    }

    /**
     * Builds a bite-sized Express session (~2 to 3 minutes, 8-9 steps max) ideal for
     * high-retention mobile micro-learning (Hackfy style) and concise educational videos.
     */
    fun buildExpressSession(lesson: Lesson): Lesson {
        val enhanced = enhanceLesson(lesson)
        if (lesson.type == LessonType.CHECKPOINT || enhanced.questions.size <= 9) {
            return enhanced
        }

        val theories = enhanced.questions.filter { it.type == QuestionType.THEORY }.take(2)
        val exercises = enhanced.questions.filter { it.type != QuestionType.THEORY }
        val targetExerciseCount = (9 - theories.size).coerceIn(5, 7)

        if (exercises.size <= targetExerciseCount) {
            return enhanced
        }

        val selected = mutableListOf<Question>()
        val usedIndices = mutableSetOf<Int>()

        fun pickByType(type: QuestionType, maxCount: Int) {
            var picked = 0
            exercises.forEachIndexed { idx, q ->
                if (picked < maxCount && idx !in usedIndices && q.type == type && selected.size < targetExerciseCount) {
                    selected.add(q)
                    usedIndices.add(idx)
                    picked++
                }
            }
        }

        // Prioritize tactile block assembly + quick interactive variety
        pickByType(QuestionType.ASSEMBLE_COMMAND, 3)
        pickByType(QuestionType.FILL_FLAG, 1)
        pickByType(QuestionType.PREDICT_OUTPUT, 1)
        pickByType(QuestionType.MATCH_COMMAND, 1)
        pickByType(QuestionType.TYPE_COMMAND, 1)

        // Fill remaining slots preserving original pedagogical order
        exercises.forEachIndexed { idx, q ->
            if (idx !in usedIndices && selected.size < targetExerciseCount) {
                selected.add(q)
                usedIndices.add(idx)
            }
        }

        val orderedExercises = exercises.filterIndexed { idx, _ -> idx in usedIndices }

        val interleaved = mutableListOf<Question>()
        if (theories.isEmpty()) {
            interleaved.addAll(orderedExercises)
        } else if (theories.size == 1) {
            interleaved.add(theories[0])
            interleaved.addAll(orderedExercises)
        } else {
            val splitPoint = (orderedExercises.size / 2).coerceAtLeast(2)
            interleaved.add(theories[0])
            interleaved.addAll(orderedExercises.take(splitPoint))
            interleaved.add(theories[1])
            interleaved.addAll(orderedExercises.drop(splitPoint))
        }

        return enhanced.copy(questions = interleaved)
    }

    /**
     * Generates 4 tactile quick-choice chips (1 correct + 3 style-matched distractors)
     * for FILL_FLAG exercises so users can tap without popping up the keyboard.
     */
    fun generateFlagChoices(question: Question): List<String> {
        val correct = question.acceptedCommands.firstOrNull()?.trim().orEmpty()
        if (correct.isBlank()) return emptyList()

        val acceptedNormalized = question.acceptedCommands
            .flatMap { listOf(it.trim(), it.trim().removePrefix("-"), "-${it.trim().removePrefix("-")}") }
            .map { it.lowercase() }
            .toSet()

        val candidatePool = when {
            correct in setOf("|", ">", ">>", "<", "/") -> listOf("|", ">", ">>", "<", "/", "2>", "&>")
            correct.length == 1 && correct[0].isLetter() -> {
                if (correct[0].isUpperCase()) {
                    listOf("A", "C", "H", "L", "R", "S", "V", "G", "U", "W", "Z")
                } else {
                    singleLetterFlagPool.filter { it[0].isLowerCase() }
                }
            }
            correct.startsWith("-") || correct.length <= 4 && correct.all { it.isLetter() } -> {
                multiFlagPool + keywordPool
            }
            else -> keywordPool + multiFlagPool
        }

        val distractors = candidatePool
            .filter { cand ->
                val norm = cand.trim().lowercase()
                norm !in acceptedNormalized && norm.removePrefix("-") !in acceptedNormalized
            }
            .distinct()
            .shuffled()
            .take(3)

        return (listOf(correct) + distractors).shuffled()
    }

    /**
     * Extracts up to [maxCount] distinctive commands or flags covered in the lesson
     * for preview chips on the lesson intro card.
     */
    fun extractKeyCommands(lesson: Lesson, maxCount: Int = 4): List<String> {
        val enhanced = enhanceLesson(lesson)
        val candidates = linkedSetOf<String>()

        enhanced.questions.forEach { q ->
            if (q.theoryCode.isNotBlank()) {
                val firstLine = q.theoryCode.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
                if (firstLine.isNotBlank() && firstLine.length <= 28) {
                    candidates.add(firstLine)
                }
            }
            q.acceptedCommands.firstOrNull()?.trim()?.let { cmd ->
                if (cmd.isNotBlank() && cmd.length <= 24) {
                    val full = if (q.type == QuestionType.FILL_FLAG && q.fillFlagPrefix.isNotBlank()) {
                        "${q.fillFlagPrefix}$cmd".trim()
                    } else cmd
                    if (full.length <= 26) candidates.add(full)
                }
            }
        }

        return candidates.take(maxCount)
    }

    /**
     * Estimates human-paced study / video duration for a given step count.
     */
    fun estimateDurationLabel(stepCount: Int): String = when {
        stepCount <= 9 -> "~2–3 min"
        stepCount <= 13 -> "~3–4 min"
        else -> "~4–5 min"
    }

    /**
     * Quote-preserving tokenizer so quoted strings like `"*.log"` or `"Hola Mundo"`
     * remain intact as a single clean clickable block.
     */
    internal fun tokenizeCommand(command: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        var quoteChar: Char? = null

        for (ch in command.trim()) {
            when {
                quoteChar != null -> {
                    current.append(ch)
                    if (ch == quoteChar) quoteChar = null
                }
                ch == '"' || ch == '\'' -> {
                    quoteChar = ch
                    current.append(ch)
                }
                ch.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            tokens.add(current.toString())
        }
        return tokens
    }

    private fun generateDistractors(correctTokens: List<String>, lessonId: String): List<String> {
        val pool = when {
            lessonId.startsWith("expert_") -> expertDistractors + advancedDistractors
            lessonId.startsWith("adv_") -> advancedDistractors + intermediateDistractors
            lessonId.startsWith("inter_") -> intermediateDistractors + basicDistractors
            else -> basicDistractors
        }
        val targetCount = when {
            correctTokens.size >= 5 -> 2
            else -> 3
        }
        val correctSet = correctTokens.map { it.lowercase() }.toSet()
        return pool
            .filter { it.lowercase() !in correctSet }
            .distinct()
            .shuffled()
            .take(targetCount)
    }

    /**
     * Curated Theory Cards mapped by lesson ID or topics.
     */
    private fun getTheoryForLesson(lesson: Lesson): List<Question> {
        val specific = specificTheories[lesson.id]
        if (!specific.isNullOrEmpty()) return specific

        val sampleCmd = lesson.questions
            .firstOrNull { it.acceptedCommands.isNotEmpty() }
            ?.acceptedCommands?.firstOrNull()
            ?: "echo \"Aprendiendo: ${lesson.title}\""

        return listOf(
            theory(
                title = "💡 Concepto Clave: ${lesson.title}",
                concept = "${lesson.description}. En Linux, cada herramienta y comando está diseñado para resolver tareas críticas de manera modular y eficiente.",
                codeSnippet = sampleCmd,
                outputSnippet = "✓ Comando ejecutado en el entorno de aprendizaje",
                proTip = "💡 Filosofía UNIX: Combina herramientas pequeñas y especializadas para crear soluciones de nivel profesional."
            ),
            theory(
                title = "⚡ Regla de Oro: Sintaxis y Opciones",
                concept = "La estructura estándar de un comando en la terminal es:\n[comando] [opciones/banderas] [argumentos]\nLas opciones modifican el comportamiento para adaptarse a tu flujo de trabajo.",
                codeSnippet = "$sampleCmd --help 2>&1 | head -n 3",
                outputSnippet = "Usage: $sampleCmd [OPTIONS]...",
                proTip = "💡 Usa las banderas combinadas y apóyate siempre en las sugerencias del sistema para máxima velocidad."
            )
        )
    }
}
