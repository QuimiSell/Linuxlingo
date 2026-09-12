package com.linuxlingo.app.data

enum class QuestionType {
    MULTIPLE_CHOICE,
    TYPE_COMMAND,
    PREDICT_OUTPUT,
    MATCH_COMMAND,
    FILL_FLAG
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
    val explanation: String,
    val simulationContext: String = "",
    val commandSnippet: String = "",
    val fillFlagPrefix: String = ""
)
