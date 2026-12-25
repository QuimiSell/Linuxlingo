package com.linuxlingo.app.data

/**
 * Result of evaluating a user response.
 */
data class EvaluationResult(
    val isCorrect: Boolean,
    val terminalOutput: String = ""
)

/**
 * Open/Closed Principle (OCP) & Strategy Pattern:
 * Abstraction for evaluating diverse quiz question types without modifying ViewModel or screen logic.
 */
interface IQuestionStrategy {
    fun canHandle(type: QuestionType): Boolean
    fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult
}

private fun simulate(command: String, isCorrect: Boolean, context: String = ""): String =
    if (isCorrect) TerminalSimulator.runAccepted(command, context) else TerminalSimulator.runCommand(command, context)

class TheoryStrategy : IQuestionStrategy {
    override fun canHandle(type: QuestionType) = type == QuestionType.THEORY
    override fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult = EvaluationResult(isCorrect = true)
}

class MultipleChoiceStrategy : IQuestionStrategy {
    override fun canHandle(type: QuestionType) =
        type in setOf(QuestionType.MULTIPLE_CHOICE, QuestionType.PREDICT_OUTPUT, QuestionType.MATCH_COMMAND)

    override fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult {
        val selected = selectedOptionIndex ?: return EvaluationResult(isCorrect = false)
        val option = question.options.getOrNull(selected)
        val isCorrect = option?.isCorrect == true
        return EvaluationResult(isCorrect = isCorrect)
    }
}

class AssembleCommandStrategy : IQuestionStrategy {
    override fun canHandle(type: QuestionType) = type == QuestionType.ASSEMBLE_COMMAND

    override fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult {
        val assembledCmd = assembledTokens.joinToString(" ").trim()
        if (assembledCmd.isBlank()) return EvaluationResult(isCorrect = false)

        val isCorrect = CommandValidator.isCorrect(assembledCmd, question.acceptedCommands)
        val rawOutput = simulate(assembledCmd, isCorrect)
        val finalOutput = when {
            rawOutput.isNotBlank() && !rawOutput.startsWith("bash: ") -> rawOutput
            isCorrect -> if (rawOutput.isNotBlank()) rawOutput else "✓ Comando ejecutado con éxito (código de salida: 0)"
            else -> if (rawOutput.isNotBlank()) rawOutput else "✗ Sintaxis u orden de parámetros incorrecto"
        }
        return EvaluationResult(isCorrect = isCorrect, terminalOutput = finalOutput)
    }
}

class TypeCommandStrategy : IQuestionStrategy {
    override fun canHandle(type: QuestionType) = type == QuestionType.TYPE_COMMAND

    override fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult {
        val trimmed = commandInput.trim()
        if (trimmed.isBlank()) return EvaluationResult(isCorrect = false)

        val isCorrect = CommandValidator.isCorrect(trimmed, question.acceptedCommands)
        val rawOutput = simulate(trimmed, isCorrect, question.simulationContext)
        val finalOutput = when {
            rawOutput.isNotBlank() && !rawOutput.startsWith("bash: ") -> rawOutput
            isCorrect -> if (rawOutput.isNotBlank()) rawOutput else "✓ Comando válido (código de salida: 0)"
            else -> if (rawOutput.isNotBlank()) rawOutput else "✗ Error: sintaxis o comando incorrecto"
        }
        return EvaluationResult(isCorrect = isCorrect, terminalOutput = finalOutput)
    }
}

class FillFlagStrategy : IQuestionStrategy {
    override fun canHandle(type: QuestionType) = type == QuestionType.FILL_FLAG

    override fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult {
        val trimmed = commandInput.trim()
        if (trimmed.isBlank()) return EvaluationResult(isCorrect = false)

        val isCorrect = CommandValidator.isFlagCorrect(trimmed, question.acceptedCommands) ||
                CommandValidator.isCorrect(trimmed, question.acceptedCommands)
        val prefix = if (question.fillFlagPrefix.trim() == "$" || question.fillFlagPrefix.isBlank()) "" else question.fillFlagPrefix
        val fullCommand = "$prefix$trimmed"
        val rawOutput = simulate(fullCommand, isCorrect)
        val finalOutput = when {
            rawOutput.isNotBlank() && !rawOutput.startsWith("bash: ") -> rawOutput
            isCorrect -> if (rawOutput.isNotBlank()) rawOutput else "✓ Sintaxis aplicada correctamente (código de salida: 0)"
            else -> if (rawOutput.isNotBlank()) rawOutput else "✗ Parámetro o bandera incorrecta"
        }
        return EvaluationResult(isCorrect = isCorrect, terminalOutput = finalOutput)
    }
}

interface IAnswerEvaluator {
    fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult
}

/**
 * Composite evaluator delegating to registered strategies (OCP compliant).
 */
class CompositeAnswerEvaluator(
    private val strategies: List<IQuestionStrategy> = listOf(
        TheoryStrategy(),
        MultipleChoiceStrategy(),
        AssembleCommandStrategy(),
        TypeCommandStrategy(),
        FillFlagStrategy()
    )
) : IAnswerEvaluator {

    override fun evaluate(
        question: Question,
        selectedOptionIndex: Int?,
        commandInput: String,
        assembledTokens: List<String>
    ): EvaluationResult {
        val strategy = strategies.find { it.canHandle(question.type) }
            ?: throw IllegalArgumentException("No evaluation strategy registered for ${question.type}")
        return strategy.evaluate(question, selectedOptionIndex, commandInput, assembledTokens)
    }
}
