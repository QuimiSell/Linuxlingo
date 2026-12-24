package com.linuxlingo.app.data

enum class QuestionType {
    THEORY,
    MULTIPLE_CHOICE,
    TYPE_COMMAND,
    PREDICT_OUTPUT,
    MATCH_COMMAND,
    FILL_FLAG,
    ASSEMBLE_COMMAND
}

data class QuizOption(
    val text: String,
    val isCorrect: Boolean
)

data class Question(
    val id: String = "",
    val text: String,
    val type: QuestionType = QuestionType.MULTIPLE_CHOICE,
    val options: List<QuizOption> = emptyList(),
    val acceptedCommands: List<String> = emptyList(),
    val hint: String = "",
    val explanation: String = "",
    val simulationContext: String = "",
    val commandSnippet: String = "",
    val fillFlagPrefix: String = "",
    // Campos para aprendizaje interactivo paso a paso:
    val theoryTitle: String = "",
    val theoryConcept: String = "",
    val theoryCode: String = "",
    val theoryOutput: String = "",
    val theoryTip: String = "",
    val assembleTokens: List<String> = emptyList(),
    val distractorTokens: List<String> = emptyList()
)
