package com.linuxlingo.app.data

import kotlinx.coroutines.flow.StateFlow

/**
 * Interface Segregation Principle (ISP) & Dependency Inversion Principle (DIP).
 * Separates read-only observational queries from state-mutating operations.
 */
interface IProgressReader {
    val progress: StateFlow<UserProgress>
    fun isLessonUnlocked(lessonId: String, progress: UserProgress): Boolean
    fun isLevelUnlocked(levelId: String, progress: UserProgress): Boolean
}

interface IProgressWriter {
    suspend fun completeLesson(lessonId: String, xpReward: Int, perfect: Boolean, commandCorrectCount: Int): Set<String>
    suspend fun loseHeart(): Int
    suspend fun syncHeartRegeneration()
    suspend fun resetProgress()
    suspend fun setUsername(newUsername: String)
    suspend fun setDevUnlockAllLevels(enabled: Boolean)
    suspend fun setDevUnlockAllLessons(enabled: Boolean)
    suspend fun devCompleteAllLessons(levelId: String)
    suspend fun devResetLessonsToSequential()
    suspend fun completeOnboarding(placementScore: Int)
    suspend fun completeMission(missionId: String, xpReward: Int): Set<String>
    /** Registra el incidente del día. Devuelve el XP abonado: 0 si ya se había resuelto el de esa fecha. */
    suspend fun completeDailyIncident(date: String, rank: IncidentRank): Int
    suspend fun addPracticeXp(xp: Int, commandCorrectCount: Int): Set<String>
    fun exportProgressJson(): String
    suspend fun importProgress(json: String): Boolean
}

/**
 * Comprehensive repository contract for User Progress management.
 * Satisfies Liskov Substitution Principle (LSP) allowing alternative storage engines (memory, room, network).
 */
interface IProgressRepository : IProgressReader, IProgressWriter
