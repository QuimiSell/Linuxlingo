package com.linuxlingo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.linuxlingo.app.data.Achievements
import com.linuxlingo.app.data.CommandValidator
import com.linuxlingo.app.data.CourseData
import com.linuxlingo.app.data.Lesson
import com.linuxlingo.app.data.LessonType
import com.linuxlingo.app.data.CustomLesson
import com.linuxlingo.app.data.IncidentAttempt
import com.linuxlingo.app.data.IncidentReport
import com.linuxlingo.app.data.InteractiveLessonEngine
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.ProgressRules
import com.linuxlingo.app.data.Question
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.data.ReviewRepository
import com.linuxlingo.app.data.TerminalSimulator
import com.linuxlingo.app.data.TypingSpeed
import com.linuxlingo.app.data.IProgressRepository
import com.linuxlingo.app.data.IReviewRepository
import com.linuxlingo.app.data.IAnswerEvaluator
import com.linuxlingo.app.data.CompositeAnswerEvaluator
import com.linuxlingo.app.data.UserProgress
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    val assembledTokens: List<String> = emptyList(),
    val availableTokens: List<String> = emptyList(),
    val quizState: QuizState = QuizState.QUESTION,
    val correctCount: Int = 0,
    /** Ejercicios fallados al menos una vez, aunque luego se corrigieran. */
    val missedQuestions: Set<Int> = emptySet(),
    val commandCorrectCount: Int = 0,
    val earnedXp: Int = 0,
    val newAchievements: List<String> = emptyList(),
    val terminalOutput: String = "",
    val crownsBefore: Int = 0,
    val crownsAfter: Int = 0,
    val nextLessonId: String? = null,
    val currentCombo: Int = 0,
    val maxCombo: Int = 0,
    val isExpressSession: Boolean = false
)

class MainViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: IProgressRepository = ProgressRepository(application),
    private val reviewRepository: IReviewRepository = ReviewRepository(application),
    private val answerEvaluator: IAnswerEvaluator = CompositeAnswerEvaluator()
) : AndroidViewModel(application) {

    // Directo del repositorio: con stateIn el primer frame era un progreso vacío y parpadeaba el onboarding
    val progress: StateFlow<UserProgress> = repository.progress

    /** La consola virtual vive aquí para no perder archivos ni historial al cambiar de pestaña. */
    val terminalSession = TerminalSession()

    private val _heartCountdownMs = MutableStateFlow(0L)
    val heartCountdownMs: StateFlow<Long> = _heartCountdownMs.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _reviewDueCount = MutableStateFlow(0)
    val reviewDueCount: StateFlow<Int> = _reviewDueCount.asStateFlow()

    private val _lastActiveLessonId = MutableStateFlow<String?>(null)
    val lastActiveLessonId: StateFlow<String?> = _lastActiveLessonId.asStateFlow()

    private var pendingLessonId: String? = null
    private var isFinishing = false

    init {
        refreshReviewDueCount()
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
                    val nextRegen = userProgress.nextHeartRegenMs
                    val now = System.currentTimeMillis()
                    // Optimización: Solo consultar almacenamiento seguro cifrado cuando efectivamente expiró el temporizador
                    if (nextRegen > 0L && now >= nextRegen) {
                        repository.syncHeartRegeneration()
                    }
                    updateHeartCountdown(progress.value)
                    delay(1000)
                } else {
                    if (_heartCountdownMs.value != 0L) {
                        _heartCountdownMs.value = 0L
                    }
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
        _lastActiveLessonId.value = lessonId
    }

    fun startLesson(lessonId: String, expressMode: Boolean = false) {
        _lastActiveLessonId.value = lessonId
        val rawLesson = CourseData.getLessonById(lessonId) ?: return
        val lesson = if (expressMode) {
            InteractiveLessonEngine.buildExpressSession(rawLesson)
        } else {
            InteractiveLessonEngine.enhanceLesson(rawLesson)
        }
        val crownsBefore = progress.value.lessonCrowns[lessonId] ?: 0

        _quizState.value = QuizUiState(
            lesson = lesson,
            mode = QuizMode.LESSON,
            crownsBefore = crownsBefore,
            availableTokens = tokenBank(lesson.questions.firstOrNull()),
            isExpressSession = expressMode
        )
        pendingLessonId = null
    }

    fun getPendingLesson(): Lesson? =
        pendingLessonId?.let { id ->
            CourseData.getLessonById(id)?.let { InteractiveLessonEngine.enhanceLesson(it) }
        }

    fun getPendingExpressLesson(): Lesson? =
        pendingLessonId?.let { id ->
            CourseData.getLessonById(id)?.let { InteractiveLessonEngine.buildExpressSession(it) }
        }

    fun clearPendingLesson() {
        pendingLessonId = null
    }

    private fun tokenBank(question: Question?): List<String> =
        if (question?.type == QuestionType.ASSEMBLE_COMMAND) {
            (question.assembleTokens + question.distractorTokens).shuffled()
        } else emptyList()

    fun addAssembledToken(token: String) {
        val state = _quizState.value
        if (state.quizState != QuizState.QUESTION) return
        val available = state.availableTokens.toMutableList()
        val idx = available.indexOf(token)
        if (idx != -1) {
            available.removeAt(idx)
            _quizState.value = state.copy(
                assembledTokens = state.assembledTokens + token,
                availableTokens = available
            )
        }
    }

    fun removeAssembledToken(index: Int) {
        val state = _quizState.value
        if (state.quizState != QuizState.QUESTION) return
        if (index in state.assembledTokens.indices) {
            val token = state.assembledTokens[index]
            val assembled = state.assembledTokens.toMutableList()
            assembled.removeAt(index)
            _quizState.value = state.copy(
                assembledTokens = assembled,
                availableTokens = state.availableTokens + token
            )
        }
    }

    fun resetAssembledTokens() {
        val state = _quizState.value
        if (state.quizState != QuizState.QUESTION) return
        val q = currentQuestion() ?: return
        if (q.type == QuestionType.ASSEMBLE_COMMAND) {
            _quizState.value = state.copy(
                assembledTokens = emptyList(),
                availableTokens = tokenBank(q)
            )
        }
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
        _quizState.value = QuizUiState(
            lesson = practiceLesson,
            mode = QuizMode.PRACTICE,
            availableTokens = tokenBank(practiceLesson.questions.first())
        )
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
        _quizState.value = QuizUiState(
            lesson = reviewLesson,
            mode = QuizMode.REVIEW,
            availableTokens = tokenBank(reviewLesson.questions.first())
        )
    }

    fun getReviewDueCount(): Int = _reviewDueCount.value

    fun refreshReviewDueCount() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.Default) {
            val allQuestionIds = CourseData.getAllLessons().flatMap { it.questions }.map { it.id }
            _reviewDueCount.value = reviewRepository.getDueCount(allQuestionIds)
        }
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
        if (state.quizState != QuizState.QUESTION) return
        val lesson = state.lesson ?: return
        val question = lesson.questions.getOrNull(state.currentQuestionIndex) ?: return

        if (question.type == QuestionType.THEORY) {
            nextQuestion()
            return
        }

        val result = answerEvaluator.evaluate(
            question = question,
            selectedOptionIndex = state.selectedOptionIndex,
            commandInput = state.commandInput,
            assembledTokens = state.assembledTokens
        )

        if (result.isCorrect) {
            onCorrectAnswer(state, question, result.terminalOutput)
        } else {
            handleWrongAnswer(state, question, result.terminalOutput)
        }
    }

    private fun onCorrectAnswer(state: QuizUiState, question: Question, terminalOutput: String = "") {
        if (question.id.isNotBlank()) {
            reviewRepository.recordCorrect(question.id)
            refreshReviewDueCount()
        }
        val isCommand = question.type == QuestionType.TYPE_COMMAND || question.type == QuestionType.ASSEMBLE_COMMAND
        val newCombo = state.currentCombo + 1
        _quizState.value = state.copy(
            quizState = QuizState.CORRECT,
            correctCount = state.correctCount + 1,
            commandCorrectCount = if (isCommand) state.commandCorrectCount + 1 else state.commandCorrectCount,
            terminalOutput = terminalOutput,
            currentCombo = newCombo,
            maxCombo = maxOf(state.maxCombo, newCombo)
        )
    }

    private fun handleWrongAnswer(state: QuizUiState, question: Question, terminalOutput: String = "") {
        if (question.id.isNotBlank()) {
            reviewRepository.recordWrong(question.id)
            refreshReviewDueCount()
        }
        // El estado cambia antes de guardar: un doble toque no puede restar dos vidas
        _quizState.value = state.copy(
            quizState = QuizState.INCORRECT,
            missedQuestions = state.missedQuestions + state.currentQuestionIndex,
            terminalOutput = terminalOutput,
            currentCombo = 0
        )
        viewModelScope.launch {
            val heartsLeft = repository.loseHeart()
            if (heartsLeft <= 0 && !progress.value.isOwnerTokenActive && _quizState.value.lesson === state.lesson) {
                _quizState.value = _quizState.value.copy(quizState = QuizState.NO_HEARTS)
            }
        }
    }

    fun retryCurrentQuestion() {
        val state = _quizState.value
        val q = currentQuestion() ?: return
        _quizState.value = state.copy(
            selectedOptionIndex = null,
            commandInput = "",
            assembledTokens = emptyList(),
            availableTokens = tokenBank(q),
            quizState = QuizState.QUESTION,
            terminalOutput = ""
        )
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
                assembledTokens = emptyList(),
                availableTokens = tokenBank(lesson.questions.getOrNull(nextIndex)),
                quizState = QuizState.QUESTION,
                terminalOutput = ""
            )
        }
    }

    private fun finishQuiz(state: QuizUiState, lesson: Lesson) {
        if (isFinishing) return
        isFinishing = true
        val testableQuestions = lesson.questions.filter { it.type != QuestionType.THEORY }
        val total = testableQuestions.size.coerceAtLeast(1)
        val perfect = state.correctCount >= total && state.missedQuestions.isEmpty()
        val baseXp = when (state.mode) {
            QuizMode.PRACTICE -> (15 * state.correctCount / total).coerceAtLeast(5)
            QuizMode.REVIEW -> (15 * state.correctCount / total).coerceAtLeast(5)
            QuizMode.LESSON -> (lesson.xpReward * state.correctCount.coerceAtMost(total) / total).coerceAtLeast(5)
        }

        val lessonId = lesson.id
        // Lo que se muestra debe coincidir con lo que se abona: repetir una lección da menos XP
        val earnedXp = if (state.mode == QuizMode.LESSON) {
            ProgressRules.lessonXp(baseXp, firstTime = lessonId !in progress.value.completedLessons)
        } else baseXp
        val crownsBefore = if (state.mode == QuizMode.LESSON) state.crownsBefore else 0

        viewModelScope.launch {
            val achievements = when (state.mode) {
                QuizMode.LESSON -> repository.completeLesson(
                    lessonId = lessonId,
                    xpReward = baseXp,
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

            if (state.mode == QuizMode.LESSON) {
                _lastActiveLessonId.value = nextLesson ?: lessonId
            }

            _quizState.value = state.copy(
                quizState = QuizState.COMPLETED,
                earnedXp = earnedXp,
                newAchievements = achievements.toList(),
                crownsAfter = crownsAfter,
                nextLessonId = nextLesson
            )
            isFinishing = false
        }
    }

    fun setLastActiveLesson(lessonId: String) {
        _lastActiveLessonId.value = lessonId
    }

    fun exitQuiz() {
        _quizState.value = QuizUiState()
    }

    fun completeMission(missionId: String, xpReward: Int) {
        viewModelScope.launch {
            repository.completeMission(missionId, xpReward)
        }
    }

    fun saveIncidentAttempt(attempt: IncidentAttempt) {
        viewModelScope.launch { repository.saveIncidentAttempt(attempt) }
    }

    fun saveCustomLesson(lesson: CustomLesson) {
        viewModelScope.launch { repository.saveCustomLesson(lesson) }
    }

    fun deleteCustomLesson(id: String) {
        viewModelScope.launch { repository.deleteCustomLesson(id) }
    }

    fun setTypingSpeed(speed: TypingSpeed) {
        viewModelScope.launch { repository.setTypingSpeed(speed) }
    }

    fun completeDailyIncident(report: IncidentReport) {
        viewModelScope.launch {
            repository.completeDailyIncident(report.date.toString(), report.rank)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            reviewRepository.clearCache()
            refreshReviewDueCount()
            _lastActiveLessonId.value = null
            terminalSession.forgetAttempt()
            terminalSession.reset()
        }
    }

    fun updateUsername(newUsername: String) {
        viewModelScope.launch {
            repository.setUsername(newUsername)
        }
    }

    fun setDevUnlockAllLevels(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDevUnlockAllLevels(enabled)
        }
    }

    fun setDevUnlockAllLessons(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDevUnlockAllLessons(enabled)
        }
    }

    fun devCompleteAllLessons(levelId: String = CourseData.LEVEL_BASIC) {
        viewModelScope.launch {
            repository.devCompleteAllLessons(levelId)
        }
    }

    fun devResetLessonsToSequential() {
        viewModelScope.launch {
            repository.devResetLessonsToSequential()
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
            QuestionType.THEORY -> true
            QuestionType.ASSEMBLE_COMMAND -> state.assembledTokens.isNotEmpty()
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
