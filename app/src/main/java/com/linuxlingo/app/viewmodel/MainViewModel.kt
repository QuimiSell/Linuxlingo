package com.linuxlingo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.linuxlingo.app.data.Achievements
import com.linuxlingo.app.data.CommandValidator
import com.linuxlingo.app.data.CourseData
import com.linuxlingo.app.data.Lesson
import com.linuxlingo.app.data.LessonType
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.Question
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.data.ReviewRepository
import com.linuxlingo.app.data.TerminalSimulator
import com.linuxlingo.app.data.UserProgress
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class QuizState {
    QUESTION,
    CORRECT,
    INCORRECT,
    COMPLETED,
    NO_HEARTS
}

enum class QuizMode {
    LESSON,
    PRACTICE,
    REVIEW
}

data class QuizUiState(
    val lesson: Lesson? = null,
    val mode: QuizMode = QuizMode.LESSON,
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val commandInput: String = "",
    val quizState: QuizState = QuizState.QUESTION,
    val correctCount: Int = 0,
    val commandCorrectCount: Int = 0,
    val earnedXp: Int = 0,
    val newAchievements: List<String> = emptyList(),
    val terminalOutput: String = "",
    val crownsBefore: Int = 0,
    val crownsAfter: Int = 0,
    val nextLessonId: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application)
    private val reviewRepository = ReviewRepository(application)

    val progress: StateFlow<UserProgress> = repository.progress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProgress())

    private val _heartCountdownMs = MutableStateFlow(0L)
    val heartCountdownMs: StateFlow<Long> = _heartCountdownMs.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private var pendingLessonId: String? = null

    init {
        viewModelScope.launch {
            repository.syncHeartRegeneration()
        }
        viewModelScope.launch {
            progress.collect { userProgress ->
                if (_quizState.value.quizState == QuizState.NO_HEARTS && userProgress.hearts > 0) {
                    _quizState.value = _quizState.value.copy(quizState = QuizState.INCORRECT)
                }
                updateHeartCountdown(userProgress)
            }
        }
        viewModelScope.launch {
            while (true) {
                val userProgress = progress.value
                if (userProgress.hearts < ProgressRepository.MAX_HEARTS) {
                    repository.syncHeartRegeneration()
                    updateHeartCountdown(progress.value)
                    delay(1000)
                } else {
                    _heartCountdownMs.value = 0L
                    delay(30_000)
                }
            }
        }
    }

    private fun updateHeartCountdown(userProgress: UserProgress) {
        _heartCountdownMs.value = userProgress.millisUntilNextHeart()
    }

    fun prepareLesson(lessonId: String) {
        pendingLessonId = lessonId
    }

    fun startLesson(lessonId: String) {
        val lesson = CourseData.getLessonById(lessonId) ?: return
        val crownsBefore = progress.value.lessonCrowns[lessonId] ?: 0
        _quizState.value = QuizUiState(
            lesson = lesson,
            mode = QuizMode.LESSON,
            crownsBefore = crownsBefore
        )
        pendingLessonId = null
    }

    fun getPendingLesson(): Lesson? =
        pendingLessonId?.let { CourseData.getLessonById(it) }

    fun clearPendingLesson() {
        pendingLessonId = null
    }

    fun startPractice() {
        val completed = progress.value.completedLessons
        if (completed.isEmpty()) return

        val allQuestions = CourseData.getAllLessons()
            .filter { it.id in completed && it.type != LessonType.CHECKPOINT }
            .flatMap { lesson -> lesson.questions.map { q -> lesson to q } }
            .shuffled()
            .take(15)

        if (allQuestions.isEmpty()) return

        val practiceLesson = Lesson(
            id = "practice_session",
            title = "Modo práctica",
            description = "Repaso de lecciones completadas",
            xpReward = 15,
            questions = allQuestions.map { it.second }
        )
        _quizState.value = QuizUiState(lesson = practiceLesson, mode = QuizMode.PRACTICE)
    }

    fun startReview() {
        val allQuestionIds = CourseData.getAllLessons().flatMap { it.questions }.map { it.id }
        val dueIds = reviewRepository.getDueQuestionIds(allQuestionIds).take(15)
        if (dueIds.isEmpty()) return

        val questions = dueIds.mapNotNull { reviewRepository.getQuestionById(it) }
        if (questions.isEmpty()) return

        val reviewLesson = Lesson(
            id = "review_session",
            title = "Repasar",
            description = "Preguntas que necesitas repasar",
            xpReward = 15,
            questions = questions
        )
        _quizState.value = QuizUiState(lesson = reviewLesson, mode = QuizMode.REVIEW)
    }

    fun getReviewDueCount(): Int {
        val allQuestionIds = CourseData.getAllLessons().flatMap { it.questions }.map { it.id }
        return reviewRepository.getDueCount(allQuestionIds)
    }

    fun completeOnboarding(placementScore: Int) {
        viewModelScope.launch {
            repository.completeOnboarding(placementScore)
        }
    }

    fun selectOption(index: Int) {
        val state = _quizState.value
        if (state.quizState != QuizState.QUESTION) return
        _quizState.value = state.copy(selectedOptionIndex = index)
    }

    fun updateCommandInput(text: String) {
        val state = _quizState.value
        if (state.quizState != QuizState.QUESTION) return
        _quizState.value = state.copy(commandInput = text)
    }

    fun submitAnswer() {
        val state = _quizState.value
        val lesson = state.lesson ?: return
        val question = lesson.questions.getOrNull(state.currentQuestionIndex) ?: return

        when (question.type) {
            QuestionType.MULTIPLE_CHOICE,
            QuestionType.PREDICT_OUTPUT,
            QuestionType.MATCH_COMMAND -> submitMultipleChoice(state, question)
            QuestionType.TYPE_COMMAND -> submitCommand(state, question)
            QuestionType.FILL_FLAG -> submitFillFlag(state, question)
        }
    }

    private fun submitMultipleChoice(state: QuizUiState, question: Question) {
        val selected = state.selectedOptionIndex ?: return
        if (question.options[selected].isCorrect) {
            onCorrectAnswer(state, question)
        } else {
            handleWrongAnswer(state, question)
        }
    }

    private fun submitCommand(state: QuizUiState, question: Question) {
        if (state.commandInput.isBlank()) return
        val rawOutput = if (question.simulationContext.isNotBlank()) {
            TerminalSimulator.runCommand(state.commandInput, question.simulationContext)
        } else {
            TerminalSimulator.runCommand(state.commandInput)
        }
        val isCorrect = CommandValidator.isCorrect(state.commandInput, question.acceptedCommands)
        val finalOutput = when {
            rawOutput.isNotBlank() && !rawOutput.startsWith("bash: ") -> rawOutput
            isCorrect -> if (rawOutput.isNotBlank()) rawOutput else "✓ Comando válido (código de salida: 0)"
            else -> if (rawOutput.isNotBlank()) rawOutput else "✗ Error: sintaxis o comando incorrecto"
        }
        if (isCorrect) {
            onCorrectAnswer(state, question, finalOutput)
        } else {
            handleWrongAnswer(state, question, finalOutput)
        }
    }

    private fun submitFillFlag(state: QuizUiState, question: Question) {
        if (state.commandInput.isBlank()) return
        val isCorrect = CommandValidator.isFlagCorrect(state.commandInput, question.acceptedCommands)
        val fullCommand = "${question.fillFlagPrefix}${state.commandInput}"
        val rawOutput = TerminalSimulator.runCommand(fullCommand)
        val finalOutput = when {
            isCorrect -> if (rawOutput.isNotBlank() && !rawOutput.startsWith("bash: ")) rawOutput else "✓ Bandera aplicada correctamente"
            else -> "✗ Bandera incorrecta para este comando"
        }
        if (isCorrect) {
            onCorrectAnswer(state, question, finalOutput)
        } else {
            handleWrongAnswer(state, question, finalOutput)
        }
    }

    private fun onCorrectAnswer(state: QuizUiState, question: Question, terminalOutput: String = "") {
        if (question.id.isNotBlank()) {
            reviewRepository.recordCorrect(question.id)
        }
        val isCommand = question.type == QuestionType.TYPE_COMMAND
        _quizState.value = state.copy(
            quizState = QuizState.CORRECT,
            correctCount = state.correctCount + 1,
            commandCorrectCount = if (isCommand) state.commandCorrectCount + 1 else state.commandCorrectCount,
            terminalOutput = terminalOutput
        )
    }

    private fun handleWrongAnswer(state: QuizUiState, question: Question, terminalOutput: String = "") {
        if (question.id.isNotBlank()) {
            reviewRepository.recordWrong(question.id)
        }
        viewModelScope.launch {
            val heartsLeft = repository.loseHeart()
            if (heartsLeft <= 0) {
                _quizState.value = state.copy(quizState = QuizState.NO_HEARTS, terminalOutput = terminalOutput)
            } else {
                _quizState.value = state.copy(quizState = QuizState.INCORRECT, terminalOutput = terminalOutput)
            }
        }
    }

    fun nextQuestion() {
        val state = _quizState.value
        val lesson = state.lesson ?: return
        val nextIndex = state.currentQuestionIndex + 1

        if (nextIndex >= lesson.questions.size) {
            finishQuiz(state, lesson)
        } else {
            _quizState.value = state.copy(
                currentQuestionIndex = nextIndex,
                selectedOptionIndex = null,
                commandInput = "",
                quizState = QuizState.QUESTION,
                terminalOutput = ""
            )
        }
    }

    private fun finishQuiz(state: QuizUiState, lesson: Lesson) {
        val total = lesson.questions.size
        val perfect = state.correctCount == total
        val earnedXp = when (state.mode) {
            QuizMode.PRACTICE -> (15 * state.correctCount / total).coerceAtLeast(5)
            QuizMode.REVIEW -> (15 * state.correctCount / total).coerceAtLeast(5)
            QuizMode.LESSON -> when {
                perfect -> lesson.xpReward
                else -> (lesson.xpReward * state.correctCount / total).coerceAtLeast(5)
            }
        }

        val lessonId = lesson.id
        val crownsBefore = if (state.mode == QuizMode.LESSON) state.crownsBefore else 0

        viewModelScope.launch {
            val achievements = when (state.mode) {
                QuizMode.LESSON -> repository.completeLesson(
                    lessonId = lessonId,
                    xpReward = earnedXp,
                    perfect = perfect,
                    commandCorrectCount = state.commandCorrectCount
                )
                QuizMode.PRACTICE -> repository.addPracticeXp(earnedXp, state.commandCorrectCount)
                QuizMode.REVIEW -> repository.addPracticeXp(earnedXp, state.commandCorrectCount)
            }

            val crownsAfter = if (state.mode == QuizMode.LESSON) {
                progress.value.lessonCrowns[lessonId] ?: 0
            } else crownsBefore

            val nextLesson = if (state.mode == QuizMode.LESSON) {
                CourseData.getNextLessonId(lessonId)
            } else null

            _quizState.value = state.copy(
                quizState = QuizState.COMPLETED,
                earnedXp = earnedXp,
                newAchievements = achievements.toList(),
                crownsAfter = crownsAfter,
                nextLessonId = nextLesson
            )
        }
    }

    fun exitQuiz() {
        _quizState.value = QuizUiState()
    }

    fun completeMission(missionId: String, xpReward: Int) {
        viewModelScope.launch {
            repository.completeMission(missionId, xpReward)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
        }
    }

    fun exportProgress(): String = repository.exportProgressJson()

    fun importProgress(json: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            onResult(repository.importProgress(json))
        }
    }

    fun isLessonUnlocked(lessonId: String): Boolean {
        return repository.isLessonUnlocked(lessonId, progress.value)
    }

    fun isLevelUnlocked(levelId: String): Boolean {
        return repository.isLevelUnlocked(levelId, progress.value)
    }

    fun getCrowns(lessonId: String): Int =
        progress.value.lessonCrowns[lessonId] ?: 0

    fun canPractice(): Boolean =
        progress.value.completedLessons.any { !CourseData.isCheckpoint(it) }

    fun currentQuestion(): Question? {
        val state = _quizState.value
        return state.lesson?.questions?.getOrNull(state.currentQuestionIndex)
    }

    fun canSubmit(): Boolean {
        val state = _quizState.value
        val question = currentQuestion() ?: return false
        return when (question.type) {
            QuestionType.MULTIPLE_CHOICE,
            QuestionType.PREDICT_OUTPUT,
            QuestionType.MATCH_COMMAND -> state.selectedOptionIndex != null
            QuestionType.TYPE_COMMAND,
            QuestionType.FILL_FLAG -> state.commandInput.isNotBlank()
        }
    }

    fun getAchievementTitle(id: String): String =
        Achievements.byId(id)?.title ?: id

    fun isNextLessonUnlocked(): Boolean {
        val nextId = _quizState.value.nextLessonId ?: return false
        return isLessonUnlocked(nextId)
    }
}
