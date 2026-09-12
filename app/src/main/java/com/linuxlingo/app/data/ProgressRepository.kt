package com.linuxlingo.app.data

import android.content.Context
import android.content.SharedPreferences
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
    val completedMissions: Set<String> = emptySet()
) {
  fun millisUntilNextHeart(): Long {
    if (hearts >= ProgressRepository.MAX_HEARTS || nextHeartRegenMs <= 0L) return 0L
    return (nextHeartRegenMs - System.currentTimeMillis()).coerceAtLeast(0L)
  }
}

class ProgressRepository(context: Context) {

  private val appContext = context.applicationContext

  companion object {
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

    const val MAX_HEARTS = 5
    const val HEART_REGEN_HOURS = 5
    const val HEART_REGEN_MS = HEART_REGEN_HOURS.toLong() * 60L * 60L * 1000L
    const val XP_PER_LEVEL = 100
    const val DAILY_XP_GOAL = 50
    const val MAX_CROWNS = 3
  }

  private val prefs: SharedPreferences = AppSecurity.createEncryptedPreferences(context)
  private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

  private val _progress = MutableStateFlow(readProgress())
  val progress: StateFlow<UserProgress> = _progress.asStateFlow()

  private fun refresh() {
    _progress.value = readProgress()
  }

  private fun readProgress(): UserProgress {
    applyHeartRegeneration()
    return UserProgress(
    xp = prefs.getInt(KEY_XP, 0),
    level = prefs.getInt(KEY_LEVEL, 1),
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
    completedMissions = prefs.getStringSet(KEY_COMPLETED_MISSIONS, emptySet()) ?: emptySet()
  )
  }

  suspend fun syncHeartRegeneration() = withContext(Dispatchers.IO) {
    if (applyHeartRegeneration()) refresh()
  }

  private fun applyHeartRegeneration(): Boolean {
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

  suspend fun addPracticeXp(xp: Int, commandCorrectCount: Int): Set<String> = withContext(Dispatchers.IO) {
    val editor = prefs.edit()
    resetDailyIfNeeded(editor)
    val newXp = prefs.getInt(KEY_XP, 0) + xp
    editor.putInt(KEY_XP, newXp)
    editor.putInt(KEY_LEVEL, calculateLevel(newXp))
    editor.putInt(KEY_DAILY_XP, prefs.getInt(KEY_DAILY_XP, 0) + xp)
    editor.putString(KEY_DAILY_DATE, today())
    if (commandCorrectCount > 0) {
      editor.putInt(KEY_COMMANDS, prefs.getInt(KEY_COMMANDS, 0) + commandCorrectCount)
    }
    updateStreak(editor)
    val achievements = checkAchievements(editor)
    editor.apply()
    refresh()
    achievements
  }

  suspend fun completeLesson(
    lessonId: String,
    xpReward: Int,
    perfect: Boolean,
    commandCorrectCount: Int
  ): Set<String> = withContext(Dispatchers.IO) {
    val editor = prefs.edit()
    resetDailyIfNeeded(editor)

    val completed = (prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet()).toMutableSet()
    val firstTime = lessonId !in completed
    if (firstTime) completed.add(lessonId)
    editor.putStringSet(KEY_COMPLETED, completed)

    val crowns = parseCrowns(prefs.getStringSet(KEY_CROWNS, emptySet()) ?: emptySet()).toMutableMap()
    val currentCrowns = crowns[lessonId] ?: 0
    if (currentCrowns < MAX_CROWNS) crowns[lessonId] = (currentCrowns + 1).coerceAtMost(MAX_CROWNS)
    editor.putStringSet(KEY_CROWNS, serializeCrowns(crowns))

    val xpToAdd = if (firstTime) xpReward else (xpReward / 3).coerceAtLeast(3)
    val newXp = prefs.getInt(KEY_XP, 0) + xpToAdd
    editor.putInt(KEY_XP, newXp)
    editor.putInt(KEY_LEVEL, calculateLevel(newXp))
    editor.putInt(KEY_DAILY_XP, prefs.getInt(KEY_DAILY_XP, 0) + xpToAdd)
    editor.putString(KEY_DAILY_DATE, today())

    if (commandCorrectCount > 0) {
      editor.putInt(KEY_COMMANDS, prefs.getInt(KEY_COMMANDS, 0) + commandCorrectCount)
    }
    if (perfect) editor.putInt(KEY_PERFECT, prefs.getInt(KEY_PERFECT, 0) + 1)

    updateStreak(editor)
    unlockLevels(editor, completed)
    val achievements = checkAchievements(editor)
    editor.apply()
    refresh()
    achievements
  }

  suspend fun completeMission(
    missionId: String,
    xpReward: Int
  ): Set<String> = withContext(Dispatchers.IO) {
    val editor = prefs.edit()
    resetDailyIfNeeded(editor)

    val completed = (prefs.getStringSet(KEY_COMPLETED_MISSIONS, emptySet()) ?: emptySet()).toMutableSet()
    val firstTime = missionId !in completed
    if (firstTime) completed.add(missionId)
    editor.putStringSet(KEY_COMPLETED_MISSIONS, completed)

    val xpToAdd = if (firstTime) xpReward else (xpReward / 4).coerceAtLeast(5)
    val newXp = prefs.getInt(KEY_XP, 0) + xpToAdd
    editor.putInt(KEY_XP, newXp)
    editor.putInt(KEY_LEVEL, calculateLevel(newXp))
    editor.putInt(KEY_DAILY_XP, prefs.getInt(KEY_DAILY_XP, 0) + xpToAdd)
    editor.putString(KEY_DAILY_DATE, today())

    updateStreak(editor)
    val achievements = checkAchievements(editor)
    editor.apply()
    refresh()
    achievements
  }

  suspend fun loseHeart(): Int = withContext(Dispatchers.IO) {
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

  suspend fun resetProgress() = withContext(Dispatchers.IO) {
    prefs.edit().clear().apply()
    refresh()
  }

  suspend fun completeOnboarding(placementScore: Int) = withContext(Dispatchers.IO) {
    val editor = prefs.edit()
    editor.putBoolean(KEY_ONBOARDING, true)
    editor.putInt(KEY_PLACEMENT, placementScore)
    applyPlacementSkip(editor, placementScore)
    editor.apply()
    refresh()
  }

  private fun applyPlacementSkip(editor: SharedPreferences.Editor, score: Int) {
    val allLessons = CourseData.getAllLessons().filter { it.type != LessonType.CHECKPOINT }
    val lessonsToComplete = when {
      score >= 6 -> allLessons.take(8)
      score >= 4 -> allLessons.take(5)
      score >= 2 -> allLessons.take(2)
      else -> emptyList()
    }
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

  fun exportProgressJson(): String = ProgressBackup.exportToJson(appContext)

  suspend fun importProgress(json: String): Boolean = withContext(Dispatchers.IO) {
    val ok = ProgressBackup.importFromJson(appContext, json)
    if (ok) refresh()
    ok
  }

  fun isLessonUnlocked(lessonId: String, progress: UserProgress): Boolean {
    val level = CourseData.getLevelForLesson(lessonId) ?: return false
    if (level.id !in progress.unlockedLevels) return false
    val allInLevel = level.allLessons
    val index = allInLevel.indexOfFirst { it.id == lessonId }
    if (index <= 0) return true
    return allInLevel[index - 1].id in progress.completedLessons
  }

  fun isLevelUnlocked(levelId: String, progress: UserProgress) =
    levelId in progress.unlockedLevels

  private fun unlockLevels(editor: SharedPreferences.Editor, completed: Set<String>) {
    val unlocked = (prefs.getStringSet(KEY_UNLOCKED_LEVELS, setOf(CourseData.LEVEL_BASIC))
      ?: setOf(CourseData.LEVEL_BASIC)).toMutableSet()
    if (CourseData.CHECKPOINT_BASIC in completed) unlocked.add(CourseData.LEVEL_INTERMEDIATE)
    if (CourseData.CHECKPOINT_INTERMEDIATE in completed) unlocked.add(CourseData.LEVEL_ADVANCED)
    if (CourseData.CHECKPOINT_ADVANCED in completed) unlocked.add(CourseData.LEVEL_EXPERT)
    editor.putStringSet(KEY_UNLOCKED_LEVELS, unlocked)
  }

  private fun checkAchievements(editor: SharedPreferences.Editor): Set<String> {
    val before = (prefs.getStringSet(KEY_ACHIEVEMENTS, emptySet()) ?: emptySet()).toMutableSet()
    val current = before.toMutableSet()
    val streak = prefs.getInt(KEY_STREAK, 0)
    val level = prefs.getInt(KEY_LEVEL, 1)
    val perfectCount = prefs.getInt(KEY_PERFECT, 0)
    val commands = prefs.getInt(KEY_COMMANDS, 0)
    val completed = prefs.getStringSet(KEY_COMPLETED, emptySet()) ?: emptySet()
    val crowns = parseCrowns(prefs.getStringSet(KEY_CROWNS, emptySet()) ?: emptySet())
    val dailyXp = prefs.getInt(KEY_DAILY_XP, 0)
    val threeCrowns = crowns.values.count { it >= MAX_CROWNS }

    fun unlock(id: String) {
      if (id !in current) {
        current.add(id)
        Achievements.byId(id)?.let { editor.putInt(KEY_XP, prefs.getInt(KEY_XP, 0) + it.xpBonus) }
      }
    }

    if (completed.isNotEmpty()) unlock("first_lesson")
    if (streak >= 3) unlock("streak_3")
    if (streak >= 7) unlock("streak_7")
    if (streak >= 30) unlock("streak_30")
    if (level >= 5) unlock("level_5")
    if (level >= 10) unlock("level_10")
    if (dailyXp >= DAILY_XP_GOAL) unlock("daily_goal")
    if (commands >= 25) unlock("commands_25")
    if (commands >= 75) unlock("commands_75")
    if (threeCrowns >= 10) unlock("crowns_10")
    if (perfectCount >= 5) unlock("perfect_5")
    if (CourseData.CHECKPOINT_BASIC in completed) unlock("checkpoint_1")
    if (CourseData.isLevelComplete(CourseData.LEVEL_BASIC, completed)) unlock("basic_done")
    if (CourseData.CHECKPOINT_INTERMEDIATE in completed) unlock("checkpoint_2")
    if (CourseData.isLevelComplete(CourseData.LEVEL_INTERMEDIATE, completed)) unlock("inter_done")
    if (CourseData.CHECKPOINT_ADVANCED in completed) unlock("checkpoint_3")
    if (CourseData.isLevelComplete(CourseData.LEVEL_ADVANCED, completed)) unlock("advanced_done")
    if (CourseData.CHECKPOINT_EXPERT in completed) unlock("expert_done")
    if (CourseData.isLevelComplete(CourseData.LEVEL_EXPERT, completed)) unlock("linux_master")

    val missions = prefs.getStringSet(KEY_COMPLETED_MISSIONS, emptySet()) ?: emptySet()
    if (missions.isNotEmpty()) unlock("mission_first")
    if (missions.size >= 3) unlock("missions_3")
    if (missions.size >= SysAdminMissions.allMissions.size) unlock("missions_all")

    editor.putStringSet(KEY_ACHIEVEMENTS, current)
    editor.putInt(KEY_LEVEL, calculateLevel(prefs.getInt(KEY_XP, 0)))
    return current - before
  }

  private fun resetDailyIfNeeded(editor: SharedPreferences.Editor) {
    if (prefs.getString(KEY_DAILY_DATE, "") != today()) {
      editor.putInt(KEY_DAILY_XP, 0)
      editor.putString(KEY_DAILY_DATE, today())
    }
  }

  private fun today() = LocalDate.now().format(dateFormatter)

  private fun calculateLevel(xp: Int) = (xp / XP_PER_LEVEL) + 1

  private fun updateStreak(editor: SharedPreferences.Editor) {
    val today = today()
    val lastDate = prefs.getString(KEY_LAST_DATE, "") ?: ""
    val currentStreak = prefs.getInt(KEY_STREAK, 0)
    val newStreak = when (lastDate) {
      today -> currentStreak.coerceAtLeast(1)
      LocalDate.now().minusDays(1).format(dateFormatter) -> currentStreak + 1
      else -> 1
    }
    editor.putInt(KEY_STREAK, newStreak)
    editor.putString(KEY_LAST_DATE, today)
  }

  private fun parseCrowns(raw: Set<String>): Map<String, Int> =
    raw.mapNotNull { entry ->
      val parts = entry.split("=")
      if (parts.size == 2) parts[1].toIntOrNull()?.let { parts[0] to it } else null
    }.toMap()

  private fun serializeCrowns(crowns: Map<String, Int>): Set<String> =
    crowns.map { "${it.key}=${it.value}" }.toSet()
}
