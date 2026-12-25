package com.linuxlingo.app.data

import com.linuxlingo.app.BuildConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SolidArchitectureTest {

    private val progressionPolicy: IProgressionPolicy = SequentialProgressionPolicy()
    private val answerEvaluator: IAnswerEvaluator = CompositeAnswerEvaluator()

    @Test
    fun testProgressionPolicySingleResponsibility() {
        val initial = UserProgress()
        assertTrue(progressionPolicy.isLessonUnlocked("basic_intro_1", initial))
        assertFalse(progressionPolicy.isLessonUnlocked("basic_intro_2", initial))

        val afterLesson1 = UserProgress(completedLessons = setOf("basic_intro_1"))
        assertTrue(progressionPolicy.isLessonUnlocked("basic_intro_1", afterLesson1))
        assertTrue(progressionPolicy.isLessonUnlocked("basic_intro_2", afterLesson1))
        assertFalse(progressionPolicy.isLessonUnlocked("basic_intro_3", afterLesson1))
    }

    @Test
    fun testProgressionPolicyCreatorTokenGodMode() {
        val creator = UserProgress(
            username = BuildConfig.OWNER_TOKEN,
            devUnlockAllLessons = true,
            devUnlockAllLevels = true
        )
        assertTrue(progressionPolicy.isLessonUnlocked("basic_intro_1", creator))
        assertTrue(progressionPolicy.isLessonUnlocked("basic_hardware_4", creator))
        assertTrue(progressionPolicy.isLevelUnlocked(CourseData.LEVEL_EXPERT, creator))
    }

    @Test
    fun testAnswerEvaluatorMultipleChoiceStrategy() {
        val q = Question(
            id = "test_mc",
            type = QuestionType.MULTIPLE_CHOICE,
            text = "¿Cuál es el comando?",
            options = listOf(
                QuizOption("pwd", isCorrect = true),
                QuizOption("ls", isCorrect = false)
            )
        )

        val resultCorrect = answerEvaluator.evaluate(q, selectedOptionIndex = 0, commandInput = "", assembledTokens = emptyList())
        assertTrue(resultCorrect.isCorrect)

        val resultWrong = answerEvaluator.evaluate(q, selectedOptionIndex = 1, commandInput = "", assembledTokens = emptyList())
        assertFalse(resultWrong.isCorrect)
    }

    @Test
    fun testAnswerEvaluatorAssembleCommandStrategy() {
        val q = Question(
            id = "test_assemble",
            type = QuestionType.ASSEMBLE_COMMAND,
            text = "Muestra archivos ocultos",
            acceptedCommands = listOf("ls -a", "ls -la")
        )

        val resultCorrect = answerEvaluator.evaluate(q, selectedOptionIndex = null, commandInput = "", assembledTokens = listOf("ls", "-a"))
        assertTrue(resultCorrect.isCorrect)
        assertTrue(resultCorrect.terminalOutput.isNotBlank())

        val resultWrong = answerEvaluator.evaluate(q, selectedOptionIndex = null, commandInput = "", assembledTokens = listOf("cat", "foo"))
        assertFalse(resultWrong.isCorrect)
    }

    @Test
    fun testAnswerEvaluatorFillFlagStrategy() {
        val q = Question(
            id = "test_flag",
            type = QuestionType.FILL_FLAG,
            text = "Completa la bandera",
            fillFlagPrefix = "tar -",
            acceptedCommands = listOf("czvf", "xzvf")
        )

        val resultCorrect = answerEvaluator.evaluate(q, selectedOptionIndex = null, commandInput = "czvf", assembledTokens = emptyList())
        assertTrue(resultCorrect.isCorrect)

        val resultWrong = answerEvaluator.evaluate(q, selectedOptionIndex = null, commandInput = "invalid", assembledTokens = emptyList())
        assertFalse(resultWrong.isCorrect)
    }
}
