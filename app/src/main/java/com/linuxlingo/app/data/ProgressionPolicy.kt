package com.linuxlingo.app.data

/**
 * Single Responsibility Principle (SRP):
 * Encapsulates purely the rules and business logic governing lesson and level unlocking.
 * Independent of Android storage or SharedPreferences.
 */
interface IProgressionPolicy {
    fun isLessonUnlocked(lessonId: String, progress: UserProgress): Boolean
    fun isLevelUnlocked(levelId: String, progress: UserProgress): Boolean
}

/**
 * Default sequential progression policy:
 * - Creator mode ('ClaveDeCreador') overrides if enabled.
 * - Lessons must be completed in strict sequence within each level.
 * - Checkpoint requires all regular lessons of the level to be finished.
 */
class SequentialProgressionPolicy : IProgressionPolicy {

    override fun isLessonUnlocked(lessonId: String, progress: UserProgress): Boolean {
        if (progress.isOwnerTokenActive && progress.devUnlockAllLessons) return true

        val level = CourseData.getLevelForLesson(lessonId) ?: return false
        if (progress.isOwnerTokenActive && progress.devUnlockAllLevels) {
            // Nivel permitido por panel de creador
        } else if (level.id !in progress.unlockedLevels) {
            return false
        }

        // Si la lección ya fue completada, siempre permanece accesible para repasar
        if (lessonId in progress.completedLessons) return true

        // Checkpoint requiere haber completado todas las lecciones regulares del nivel
        if (CourseData.isCheckpoint(lessonId)) {
            val regularLessons = level.allLessons.filter { it.type != LessonType.CHECKPOINT }
            return regularLessons.all { it.id in progress.completedLessons }
        }

        // Progresión estrictamente secuencial a lo largo de todo el nivel
        val allInLevel = level.allLessons
        val globalIndex = allInLevel.indexOfFirst { it.id == lessonId }
        if (globalIndex == 0) return true // Solo la primerísima lección del nivel está desbloqueada inicialmente

        // Una lección solo se desbloquea si la lección inmediatamente anterior del nivel ha sido completada
        return globalIndex > 0 && allInLevel[globalIndex - 1].id in progress.completedLessons
    }

    override fun isLevelUnlocked(levelId: String, progress: UserProgress): Boolean {
        if (progress.isOwnerTokenActive && progress.devUnlockAllLevels) return true
        return levelId in progress.unlockedLevels
    }
}
