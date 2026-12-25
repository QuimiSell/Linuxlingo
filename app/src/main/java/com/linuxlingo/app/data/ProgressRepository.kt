package com.linuxlingo.app.data

import android.content.Context
import android.content.SharedPreferences
import com.linuxlingo.app.BuildConfig
import com.linuxlingo.app.security.AppSecurity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class UserProgress(
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val hearts: Int = 5,
    val nextHeartRegenMs: Long = 0L,
    val completedLessons: Set<String> = emptySet(),
    val lessonCrowns: Map<String, Int> = emptyMap(),
    val lastActivityDate: String = "",
    val dailyXp: Int = 0,
    val dailyXpDate: String = "",
    val achievements: Set<String> = emptySet(),
    val unlockedLevels: Set<String> = setOf(CourseData.LEVEL_BASIC),
    val perfectLessons: Int = 0,
    val correctCommands: Int = 0,
    val hasCompletedOnboarding: Boolean = false,
    val placementScore: Int = 0,
    val completedMissions: Set<String> = emptySet(),
    val lastIncidentDate: String = "",
    val lastIncidentRank: String = "",
    val incidentsSolved: Int = 0,
    val incidentAttempt: IncidentAttempt? = null,
    val customLessons: List<CustomLesson> = emptyList(),
    val typingSpeed: TypingSpeed = TypingSpeed.NORMAL,
    val username: String = "Linux Learner",
    val devUnlockAllLevels: Boolean = false,
    val devUnlockAllLessons: Boolean = false
) {
  val isOwnerTokenActive: Boolean
    get() = ProgressRepository.isOwner(username)

  /** Racha y XP diario tal como cuentan hoy; los campos guardados pueden ser de otro día. */
  val activeStreak: Int
    get() = ProgressRules.activeStreak(streak, lastActivityDate, LocalDate.now())
  val todayXp: Int
    get() = ProgressRules.dailyXp(dailyXp, dailyXpDate, LocalDate.now())

  fun millisUntilNextHeart(): Long {
    if (isOwnerTokenActive) return 0L
    if (hearts >= ProgressRepository.MAX_HEARTS || nextHeartRegenMs <= 0L) return 0L
    return (nextHeartRegenMs - System.currentTimeMillis()).coerceAtLeast(0L)
  }
}

class ProgressRepository(
    context: Context,
    private val progressionPolicy: IProgressionPolicy = SequentialProgressionPolicy()
) : IProgressRepository {

  companion object {
    /** Reconoce al creador por su clave; si la app se compiló sin clave, nadie lo es. */
    fun isOwner(username: String): Boolean =
      BuildConfig.OWNER_TOKEN.isNotEmpty() && username.trim().equals(BuildConfig.OWNER_TOKEN, ignoreCase = true)

    const val DEFAULT_USERNAME = "Linux Learner"
    const val MAX_USERNAME_LENGTH = 24
    private const val KEY_USERNAME = "username"
    private const val KEY_DEV_UNLOCK_LEVELS = "dev_unlock_all_levels"
    private const val KEY_DEV_UNLOCK_LESSONS = "dev_unlock_all_lessons"
    private const val KEY_XP = "xp"
    private const val KEY_LEVEL = "level"
    private const val KEY_STREAK = "streak"
    private const val KEY_HEARTS = "hearts"
    private const val KEY_NEXT_HEART_REGEN = "next_heart_regen_ms"
    private const val KEY_COMPLETED = "completed_lessons"
    private const val KEY_CROWNS = "lesson_crowns"
    private const val KEY_LAST_DATE = "last_activity_date"
    private const val KEY_DAILY_XP = "daily_xp"
    private const val KEY_DAILY_DATE = "daily_xp_date"
    private const val KEY_ACHIEVEMENTS = "achievements"
    private const val KEY_UNLOCKED_LEVELS = "unlocked_levels"
    private const val KEY_PERFECT = "perfect_lessons"
    private const val KEY_COMMANDS = "correct_commands"
    private const val KEY_ONBOARDING = "has_completed_onboarding"
    private const val KEY_PLACEMENT = "placement_score"
    private const val KEY_COMPLETED_MISSIONS = "completed_missions"
    private const val KEY_INCIDENT_DATE = "last_incident_date"
    private const val KEY_INCIDENT_RANK = "last_incident_rank"
    private const val KEY_INCIDENTS_SOLVED = "incidents_solved"
    private const val KEY_INCIDENT_ATTEMPT = "incident_attempt"
    private const val KEY_TYPING_SPEED = "typing_speed"

    const val MAX_HEARTS = 5
    const val HEART_REGEN_HOURS = 5
    const val HEART_REGEN_MS = HEART_REGEN_HOURS.toLong() * 60L * 60L * 1000L
    const val XP_PER_LEVEL = 100
    const val DAILY_XP_GOAL = 50
    const val MAX_CROWNS = 3

    /** Lecciones que se dan por superadas según los aciertos de la prueba de nivel. */
    fun lessonsSkippedForScore(score: Int): Int = when {
      score >= 6 -> 8
      score >= 4 -> 5
      score >= 2 -> 2
      else -> 0
    }

    private val defaultPolicy: IProgressionPolicy = SequentialProgressionPolicy()

    fun isLessonUnlocked(lessonId: String, progress: UserProgress): Boolean =
      defaultPolicy.isLessonUnlocked(lessonId, progress)

    fun isLevelUnlocked(levelId: String, progress: UserProgress): Boolean =
      defaultPolicy.isLevelUnlocked(levelId, progress)
  }

  private val prefs: SharedPreferences = AppSecurity.getEncryptedPreferences(context)
  private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

  private val _progress = MutableStateFlow(readProgress())
  override val progress: StateFlow<UserProgress> = _progress.asStateFlow()

  private fun refresh() {
    _progress.value = readProgress()
  }

  private fun readProgress(): UserProgress {
    applyHeartRegeneration()
    return UserProgress(
    xp = prefs.getInt(KEY_XP, 0),
    level = ProgressRules.levelFor(prefs.getInt(KEY_XP, 0)),
    streak = prefs.getInt(KEY_STREAK, 0),
    hearts = prefs.getInt(KEY_HEARTS, MAX_HEARTS),
    nextHeartRegenMs = prefs.getLong(KEY_NEXT_HEART_REGEN, 0L),
    completedLessons = prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet(),
    lessonCrowns = parseCrowns(prefs.getStringSet(KEY_CROWNS, emptySet()) ?: emptySet()),
    lastActivityDate = prefs.getString(KEY_LAST_DATE, "") ?: "",
    dailyXp = prefs.getInt(KEY_DAILY_XP, 0),
    dailyXpDate = prefs.getString(KEY_DAILY_DATE, "") ?: "",
    achievements = prefs.getStringSet(KEY_ACHIEVEMENTS, emptySet()) ?: emptySet(),
    unlockedLevels = prefs.getStringSet(KEY_UNLOCKED_LEVELS, setOf(CourseData.LEVEL_BASIC))
      ?: setOf(CourseData.LEVEL_BASIC),
    perfectLessons = prefs.getInt(KEY_PERFECT, 0),
    correctCommands = prefs.getInt(KEY_COMMANDS, 0),
    hasCompletedOnboarding = prefs.getBoolean(KEY_ONBOARDING, false),
    placementScore = prefs.getInt(KEY_PLACEMENT, 0),
    completedMissions = prefs.getStringSet(KEY_COMPLETED_MISSIONS, emptySet()) ?: emptySet(),
    lastIncidentDate = prefs.getString(KEY_INCIDENT_DATE, "") ?: "",
    lastIncidentRank = prefs.getString(KEY_INCIDENT_RANK, "") ?: "",
    incidentsSolved = prefs.getInt(KEY_INCIDENTS_SOLVED, 0),
    incidentAttempt = IncidentAttempt.decode(prefs.getString(KEY_INCIDENT_ATTEMPT, "") ?: ""),
    customLessons = CustomLessons.load(prefs),
    typingSpeed = TypingSpeed.fromName(prefs.getString(KEY_TYPING_SPEED, null)),
    username = prefs.getString(KEY_USERNAME, DEFAULT_USERNAME) ?: DEFAULT_USERNAME,
    devUnlockAllLevels = if (isOwner(prefs.getString(KEY_USERNAME, "") ?: "")) prefs.getBoolean(KEY_DEV_UNLOCK_LEVELS, true) else false,
    devUnlockAllLessons = if (isOwner(prefs.getString(KEY_USERNAME, "") ?: "")) prefs.getBoolean(KEY_DEV_UNLOCK_LESSONS, true) else false
  )
  }

  override suspend fun syncHeartRegeneration() = withContext(Dispatchers.IO) {
    if (applyHeartRegeneration()) refresh()
  }

  private fun applyHeartRegeneration(): Boolean {
    val currentUsername = prefs.getString(KEY_USERNAME, DEFAULT_USERNAME) ?: DEFAULT_USERNAME
    if (isOwner(currentUsername)) {
      if (prefs.getInt(KEY_HEARTS, MAX_HEARTS) < MAX_HEARTS) {
        prefs.edit().putInt(KEY_HEARTS, MAX_HEARTS).putLong(KEY_NEXT_HEART_REGEN, 0L).apply()
        return true
      }
      return false
    }

    var hearts = prefs.getInt(KEY_HEARTS, MAX_HEARTS)
    var nextRegen = prefs.getLong(KEY_NEXT_HEART_REGEN, 0L)
    val now = System.currentTimeMillis()

    if (hearts < MAX_HEARTS && nextRegen == 0L) {
      nextRegen = now + HEART_REGEN_MS
    }

    var changed = false
    while (hearts < MAX_HEARTS && nextRegen > 0L && now >= nextRegen) {
      hearts++
      changed = true
      nextRegen = if (hearts < MAX_HEARTS) nextRegen + HEART_REGEN_MS else 0L
    }

    if (changed || (hearts < MAX_HEARTS && prefs.getLong(KEY_NEXT_HEART_REGEN, 0L) == 0L)) {
      prefs.edit()
        .putInt(KEY_HEARTS, hearts)
        .putLong(KEY_NEXT_HEART_REGEN, nextRegen)
        .apply()
      return true
    }
    return changed
  }

  private fun scheduleHeartRegeneration(editor: SharedPreferences.Editor, heartsBeforeLoss: Int, heartsAfterLoss: Int) {
    if (heartsAfterLoss >= MAX_HEARTS) {
      editor.putLong(KEY_NEXT_HEART_REGEN, 0L)
      return
    }
    val currentTimer = prefs.getLong(KEY_NEXT_HEART_REGEN, 0L)
    if (currentTimer <= 0L || heartsBeforeLoss >= MAX_HEARTS) {
      editor.putLong(KEY_NEXT_HEART_REGEN, System.currentTimeMillis() + HEART_REGEN_MS)
    }
  }

  override suspend fun addPracticeXp(xp: Int, commandCorrectCount: Int): Set<String> = withContext(Dispatchers.IO) {
    val editor = prefs.edit()
    addXp(editor, xp)
    if (commandCorrectCount > 0) {
      editor.putInt(KEY_COMMANDS, prefs.getInt(KEY_COMMANDS, 0) + commandCorrectCount)
    }
    updateStreak(editor)
    editor.apply()
    val achievements = awardAchievements()
    refresh()
    achievements
  }

  override suspend fun completeLesson(
    lessonId: String,
    xpReward: Int,
    perfect: Boolean,
    commandCorrectCount: Int
  ): Set<String> = withContext(Dispatchers.IO) {
    val editor = prefs.edit()

    val completed = (prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet()).toMutableSet()
    val firstTime = lessonId !in completed
    if (firstTime) completed.add(lessonId)
    editor.putStringSet(KEY_COMPLETED, completed)

    val crowns = parseCrowns(prefs.getStringSet(KEY_CROWNS, emptySet()) ?: emptySet()).toMutableMap()
    val currentCrowns = crowns[lessonId] ?: 0
    if (currentCrowns < MAX_CROWNS) crowns[lessonId] = (currentCrowns + 1).coerceAtMost(MAX_CROWNS)
    editor.putStringSet(KEY_CROWNS, serializeCrowns(crowns))

    val xpToAdd = ProgressRules.lessonXp(xpReward, firstTime)
    addXp(editor, xpToAdd)

    if (commandCorrectCount > 0) {
      editor.putInt(KEY_COMMANDS, prefs.getInt(KEY_COMMANDS, 0) + commandCorrectCount)
    }
    if (perfect) editor.putInt(KEY_PERFECT, prefs.getInt(KEY_PERFECT, 0) + 1)

    updateStreak(editor)
    unlockLevels(editor, completed)
    editor.apply()
    val achievements = awardAchievements()
    refresh()
    achievements
  }

  override suspend fun completeMission(
    missionId: String,
    xpReward: Int
  ): Set<String> = withContext(Dispatchers.IO) {
    val editor = prefs.edit()

    val completed = (prefs.getStringSet(KEY_COMPLETED_MISSIONS, emptySet()) ?: emptySet()).toMutableSet()
    val firstTime = missionId !in completed
    if (firstTime) completed.add(missionId)
    editor.putStringSet(KEY_COMPLETED_MISSIONS, completed)

    val xpToAdd = ProgressRules.missionXp(xpReward, firstTime)
    addXp(editor, xpToAdd)

    updateStreak(editor)
    editor.apply()
    val achievements = awardAchievements()
    refresh()
    achievements
  }

  override suspend fun completeDailyIncident(date: String, rank: IncidentRank): Int = withContext(Dispatchers.IO) {
    if (prefs.getString(KEY_INCIDENT_DATE, "") == date) return@withContext 0
    val editor = prefs.edit()
      .putString(KEY_INCIDENT_DATE, date)
      .putString(KEY_INCIDENT_RANK, rank.name)
      .putInt(KEY_INCIDENTS_SOLVED, prefs.getInt(KEY_INCIDENTS_SOLVED, 0) + 1)
    addXp(editor, rank.xp)
    updateStreak(editor)
    editor.apply()
    awardAchievements()
    refresh()
    rank.xp
  }

  override suspend fun saveIncidentAttempt(attempt: IncidentAttempt) = withContext(Dispatchers.IO) {
    prefs.edit().putString(KEY_INCIDENT_ATTEMPT, attempt.encode()).apply()
    refresh()
  }

  override suspend fun saveCustomLesson(lesson: CustomLesson) = withContext(Dispatchers.IO) {
    CustomLessons.save(prefs, lesson)
    refresh()
  }

  override suspend fun deleteCustomLesson(id: String) = withContext(Dispatchers.IO) {
    CustomLessons.delete(prefs, id)
    refresh()
  }

  override suspend fun setTypingSpeed(speed: TypingSpeed) = withContext(Dispatchers.IO) {
    prefs.edit().putString(KEY_TYPING_SPEED, speed.name).apply()
    refresh()
  }

  override suspend fun loseHeart(): Int = withContext(Dispatchers.IO) {
    val currentUsername = prefs.getString(KEY_USERNAME, DEFAULT_USERNAME) ?: DEFAULT_USERNAME
    if (isOwner(currentUsername)) {
      // Dueño del sistema: vidas infinitas
      return@withContext MAX_HEARTS
    }
    applyHeartRegeneration()
    val current = prefs.getInt(KEY_HEARTS, MAX_HEARTS)
    val remaining = (current - 1).coerceAtLeast(0)
    val editor = prefs.edit()
    editor.putInt(KEY_HEARTS, remaining)
    scheduleHeartRegeneration(editor, current, remaining)
    editor.apply()
    refresh()
    remaining
  }

    override suspend fun setDevUnlockAllLevels(enabled: Boolean) = withContext(Dispatchers.IO) {
    prefs.edit().putBoolean(KEY_DEV_UNLOCK_LEVELS, enabled).apply()
    refresh()
  }

  override suspend fun setDevUnlockAllLessons(enabled: Boolean) = withContext(Dispatchers.IO) {
    prefs.edit().putBoolean(KEY_DEV_UNLOCK_LESSONS, enabled).apply()
    refresh()
  }

  override suspend fun devCompleteAllLessons(levelId: String) = withContext(Dispatchers.IO) {
    val level = CourseData.getLevelById(levelId) ?: return@withContext
    val current = (prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet()).toMutableSet()
    level.allLessons.forEach { current.add(it.id) }
    val editor = prefs.edit().putStringSet(KEY_COMPLETED, current)
    unlockLevels(editor, current)
    editor.apply()
    refresh()
  }

  override suspend fun devResetLessonsToSequential() = withContext(Dispatchers.IO) {
    prefs.edit()
      .putBoolean(KEY_DEV_UNLOCK_LEVELS, false)
      .putBoolean(KEY_DEV_UNLOCK_LESSONS, false)
      .putStringSet(KEY_COMPLETED, emptySet())
      .putStringSet(KEY_UNLOCKED_LEVELS, setOf(CourseData.LEVEL_BASIC))
      .apply()
    refresh()
  }

  override suspend fun setUsername(newUsername: String) = withContext(Dispatchers.IO) {
    val trimmed = newUsername.trim().take(MAX_USERNAME_LENGTH).ifEmpty { DEFAULT_USERNAME }
    val editor = prefs.edit().putString(KEY_USERNAME, trimmed)
    if (isOwner(trimmed)) {
      editor.putInt(KEY_HEARTS, MAX_HEARTS)
      editor.putLong(KEY_NEXT_HEART_REGEN, 0L)
    }
    editor.apply()
    refresh()
  }

  override suspend fun resetProgress() = withContext(Dispatchers.IO) {
    // Las lecciones propias son trabajo del autor, no progreso: borrar el progreso no las toca
    val lessons = CustomLessons.load(prefs)
    val speed = TypingSpeed.fromName(prefs.getString(KEY_TYPING_SPEED, null))
    prefs.edit().clear().apply()
    CustomLessons.store(prefs, lessons)
    prefs.edit().putString(KEY_TYPING_SPEED, speed.name).apply()
    refresh()
  }

  override suspend fun completeOnboarding(placementScore: Int) = withContext(Dispatchers.IO) {
    val editor = prefs.edit()
    editor.putBoolean(KEY_ONBOARDING, true)
    editor.putInt(KEY_PLACEMENT, placementScore)
    applyPlacementSkip(editor, placementScore)
    editor.apply()
    refresh()
  }

  private fun applyPlacementSkip(editor: SharedPreferences.Editor, score: Int) {
    val allLessons = CourseData.getAllLessons().filter { it.type != LessonType.CHECKPOINT }
    val lessonsToComplete = allLessons.take(lessonsSkippedForScore(score))
    if (lessonsToComplete.isEmpty()) return

    val completed = (prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet()).toMutableSet()
    lessonsToComplete.forEach { completed.add(it.id) }
    editor.putStringSet(KEY_COMPLETED, completed)

    val crowns = parseCrowns(prefs.getStringSet(KEY_CROWNS, emptySet()) ?: emptySet()).toMutableMap()
    lessonsToComplete.forEach { lesson ->
      if ((crowns[lesson.id] ?: 0) < 1) crowns[lesson.id] = 1
    }
    editor.putStringSet(KEY_CROWNS, serializeCrowns(crowns))

  }

  fun hasCompletedOnboarding(): Boolean =
    prefs.getBoolean(KEY_ONBOARDING, false)

  override fun exportProgressJson(): String = ProgressBackup.exportToJson(prefs)

  override suspend fun importProgress(json: String): Boolean = withContext(Dispatchers.IO) {
    val ok = ProgressBackup.importFromJson(prefs, json)
    if (ok) refresh()
    ok
  }

  override fun isLessonUnlocked(lessonId: String, progress: UserProgress): Boolean =
    progressionPolicy.isLessonUnlocked(lessonId, progress)

  override fun isLevelUnlocked(levelId: String, progress: UserProgress): Boolean =
    progressionPolicy.isLevelUnlocked(levelId, progress)

  private fun unlockLevels(editor: SharedPreferences.Editor, completed: Set<String>) {
    val unlocked = (prefs.getStringSet(KEY_UNLOCKED_LEVELS, setOf(CourseData.LEVEL_BASIC))
      ?: setOf(CourseData.LEVEL_BASIC)).toMutableSet()
    if (CourseData.CHECKPOINT_BASIC in completed) unlocked.add(CourseData.LEVEL_INTERMEDIATE)
    if (CourseData.CHECKPOINT_INTERMEDIATE in completed) unlocked.add(CourseData.LEVEL_ADVANCED)
    if (CourseData.CHECKPOINT_ADVANCED in completed) unlocked.add(CourseData.LEVEL_EXPERT)
    if (CourseData.CHECKPOINT_EXPERT in completed) unlocked.add(CourseData.LEVEL_MASTER)
    editor.putStringSet(KEY_UNLOCKED_LEVELS, unlocked)
  }

  private fun addXp(editor: SharedPreferences.Editor, xp: Int) {
    val todayXp = ProgressRules.dailyXp(
      prefs.getInt(KEY_DAILY_XP, 0), prefs.getString(KEY_DAILY_DATE, "") ?: "", LocalDate.now()
    )
    editor.putInt(KEY_XP, prefs.getInt(KEY_XP, 0) + xp)
    editor.putInt(KEY_LEVEL, ProgressRules.levelFor(prefs.getInt(KEY_XP, 0) + xp))
    editor.putInt(KEY_DAILY_XP, todayXp + xp)
    editor.putString(KEY_DAILY_DATE, today())
  }

  /** Debe llamarse con los cambios ya aplicados: evalúa los logros sobre el estado guardado. */
  private fun awardAchievements(): Set<String> {
    val current = readProgress()
    val awards = ProgressRules.award(current)
    if (awards.newAchievements.isNotEmpty()) {
      prefs.edit()
        .putStringSet(KEY_ACHIEVEMENTS, current.achievements + awards.newAchievements)
        .putInt(KEY_XP, awards.xp)
        .putInt(KEY_LEVEL, awards.level)
        .apply()
    }
    return awards.newAchievements
  }

  private fun today() = LocalDate.now().format(dateFormatter)

  private fun updateStreak(editor: SharedPreferences.Editor) {
    val lastDate = prefs.getString(KEY_LAST_DATE, "") ?: ""
    editor.putInt(KEY_STREAK, ProgressRules.nextStreak(prefs.getInt(KEY_STREAK, 0), lastDate, LocalDate.now()))
    editor.putString(KEY_LAST_DATE, today())
  }

  private fun parseCrowns(raw: Set<String>): Map<String, Int> =
    raw.mapNotNull { entry ->
      val parts = entry.split("=")
      if (parts.size == 2) parts[1].toIntOrNull()?.let { parts[0] to it } else null
    }.toMap()

  private fun serializeCrowns(crowns: Map<String, Int>): Set<String> =
    crowns.map { "${it.key}=${it.value}" }.toSet()
}
