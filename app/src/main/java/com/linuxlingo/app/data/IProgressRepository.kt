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
    /** Guarda cómo va el incidente del día, para que salir y volver no lo ponga a cero. */
    suspend fun saveIncidentAttempt(attempt: IncidentAttempt)
    /** Crea la lección o sustituye la que tenga el mismo id. */
    suspend fun saveCustomLesson(lesson: CustomLesson)
    suspend fun deleteCustomLesson(id: String)
    suspend fun setTypingSpeed(speed: TypingSpeed)
    suspend fun addPracticeXp(xp: Int, commandCorrectCount: Int): Set<String>
    fun exportProgressJson(): String
    suspend fun importProgress(json: String): Boolean
}

/**
 * Comprehensive repository contract for User Progress management.
 * Satisfies Liskov Substitution Principle (LSP) allowing alternative storage engines (memory, room, network).
 */
interface IProgressRepository : IProgressReader, IProgressWriter
