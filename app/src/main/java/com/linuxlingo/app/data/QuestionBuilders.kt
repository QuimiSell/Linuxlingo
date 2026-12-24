package com.linuxlingo.app.data

object QuestionBuilders {

    private var counter = 0

    private fun genId(type: String): String = "q_${type}_${++counter}"

    fun mc(
        text: String,
        correct: String,
        w1: String,
        w2: String,
        w3: String,
        explanation: String
    ) = Question(
        id = genId("mc"),
        text = text,
        type = QuestionType.MULTIPLE_CHOICE,
        options = listOf(
            QuizOption(correct, true),
            QuizOption(w1, false),
            QuizOption(w2, false),
            QuizOption(w3, false)
        ).shuffled(),
        explanation = explanation
    )

    fun cmd(
        text: String,
        commands: List<String>,
        hint: String,
        explanation: String,
        simulationContext: String = ""
    ) = Question(
        id = genId("cmd"),
        text = text,
        type = QuestionType.TYPE_COMMAND,
        acceptedCommands = commands,
        hint = hint,
        explanation = explanation,
        simulationContext = simulationContext
    )

    fun predictOutput(
        text: String,
        commandSnippet: String,
        correct: String,
        w1: String,
        w2: String,
        w3: String,
        explanation: String,
        simulationContext: String = ""
    ) = Question(
        id = genId("predict"),
        text = text,
        type = QuestionType.PREDICT_OUTPUT,
        commandSnippet = commandSnippet,
        simulationContext = simulationContext,
        options = listOf(
            QuizOption(correct, true),
            QuizOption(w1, false),
            QuizOption(w2, false),
            QuizOption(w3, false)
        ).shuffled(),
        explanation = explanation
    )

    fun predictOutput(
        text: String,
        correct: String,
        w1: String,
        w2: String,
        w3: String,
        explanation: String
    ) = Question(
        id = genId("predict"),
        text = text,
        type = QuestionType.PREDICT_OUTPUT,
        commandSnippet = "",
        options = listOf(
            QuizOption(correct, true),
            QuizOption(w1, false),
            QuizOption(w2, false),
            QuizOption(w3, false)
        ).shuffled(),
        explanation = explanation
    )

    fun matchCommand(
        text: String,
        correct: String,
        w1: String,
        w2: String,
        w3: String,
        explanation: String
    ) = Question(
        id = genId("match"),
        text = text,
        type = QuestionType.MATCH_COMMAND,
        options = listOf(
            QuizOption(correct, true),
            QuizOption(w1, false),
            QuizOption(w2, false),
            QuizOption(w3, false)
        ).shuffled(),
        explanation = explanation
    )

    fun matchCommand(
        text: String,
        pairs: Map<String, String>,
        explanation: String
    ): Question {
        val keys = pairs.keys.toList()
        val values = pairs.values.toList()
        val correctOpt = if (keys.isNotEmpty()) "${keys[0]} -> ${values[0]}" else "Correcto"
        val w1 = if (keys.size > 1 && values.size > 1) "${keys[0]} -> ${values[1]}" else "Incorrecto 1"
        val w2 = if (keys.size > 2 && values.size > 2) "${keys[1]} -> ${values[2]}" else "Incorrecto 2"
        val w3 = if (keys.size > 3 && values.size > 3) "${keys[2]} -> ${values[3]}" else "Incorrecto 3"
        return Question(
            id = genId("match"),
            text = text,
            type = QuestionType.MATCH_COMMAND,
            options = listOf(
                QuizOption(correctOpt, true),
                QuizOption(w1, false),
                QuizOption(w2, false),
                QuizOption(w3, false)
            ).shuffled(),
            explanation = explanation
        )
    }

    fun matchCommand(
        text: String,
        pairs: Map<String, String>,
        hint: String,
        explanation: String
    ): Question {
        val keys = pairs.keys.toList()
        val values = pairs.values.toList()
        val correctOpt = if (keys.isNotEmpty()) "${keys[0]} -> ${values[0]}" else "Correcto"
        val w1 = if (keys.size > 1 && values.size > 1) "${keys[0]} -> ${values[1]}" else "Incorrecto 1"
        val w2 = if (keys.size > 2 && values.size > 2) "${keys[1]} -> ${values[2]}" else "Incorrecto 2"
        val w3 = if (keys.size > 3 && values.size > 3) "${keys[2]} -> ${values[3]}" else "Incorrecto 3"
        return Question(
            id = genId("match"),
            text = "$text ($hint)",
            type = QuestionType.MATCH_COMMAND,
            options = listOf(
                QuizOption(correctOpt, true),
                QuizOption(w1, false),
                QuizOption(w2, false),
                QuizOption(w3, false)
            ).shuffled(),
            explanation = explanation
        )
    }

    fun fillFlag(
        text: String,
        prefix: String,
        answers: List<String>,
        hint: String,
        explanation: String
    ) = Question(
        id = genId("flag"),
        text = text,
        type = QuestionType.FILL_FLAG,
        fillFlagPrefix = if (prefix.isBlank()) "$ " else prefix,
        acceptedCommands = answers,
        hint = hint,
        explanation = explanation
    )

    fun theory(
        title: String,
        concept: String,
        codeSnippet: String = "",
        outputSnippet: String = "",
        proTip: String = "",
        simulationContext: String = ""
    ) = Question(
        id = genId("theory"),
        text = title,
        type = QuestionType.THEORY,
        theoryTitle = title,
        theoryConcept = concept,
        theoryCode = codeSnippet,
        theoryOutput = outputSnippet,
        theoryTip = proTip,
        simulationContext = simulationContext,
        explanation = concept
    )

    fun assemble(
        text: String,
        correctTokens: List<String>,
        distractors: List<String> = emptyList(),
        hint: String = "",
        explanation: String = ""
    ) = Question(
        id = genId("assemble"),
        text = text,
        type = QuestionType.ASSEMBLE_COMMAND,
        acceptedCommands = listOf(correctTokens.joinToString(" ")),
        assembleTokens = correctTokens,
        distractorTokens = distractors,
        hint = hint,
        explanation = explanation
    )
}
