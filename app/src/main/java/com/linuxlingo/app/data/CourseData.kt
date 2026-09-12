package com.linuxlingo.app.data

object CourseData {
    const val LEVEL_BASIC = "level_basic"
    const val LEVEL_INTERMEDIATE = "level_intermediate"
    const val LEVEL_ADVANCED = "level_advanced"
    const val LEVEL_EXPERT = "level_expert"
    const val CHECKPOINT_BASIC = "checkpoint_basic"
    const val CHECKPOINT_INTERMEDIATE = "checkpoint_intermediate"
    const val CHECKPOINT_ADVANCED = "checkpoint_advanced"
    const val CHECKPOINT_EXPERT = "checkpoint_expert"

    val levels = listOf(
        CourseLevelBasic.level,
        CourseLevelIntermediate.level,
        CourseLevelAdvanced.level,
        CourseLevelExpert.level
    )
    val units get() = levels.flatMap { it.units } // backward compat
    fun getLessonById(id: String) = levels.flatMap { it.allLessons }.find { it.id == id }
    fun getAllLessons() = levels.flatMap { it.allLessons }
    fun getLevelById(id: String) = levels.find { it.id == id }
    fun getLevelForLesson(lessonId: String) =
        levels.find { level -> level.allLessons.any { it.id == lessonId } }
    fun getLessonIndex(lessonId: String) = getAllLessons().indexOfFirst { it.id == lessonId }
    fun getNextLessonId(currentLessonId: String): String? {
        val all = getAllLessons()
        val idx = all.indexOfFirst { it.id == currentLessonId }
        if (idx < 0 || idx >= all.size - 1) return null
        return all[idx + 1].id
    }
    fun isCheckpoint(lessonId: String) = getLessonById(lessonId)?.type == LessonType.CHECKPOINT
    fun isLevelComplete(levelId: String, completed: Set<String>): Boolean {
        val level = getLevelById(levelId) ?: return false
        return level.allLessons.all { it.id in completed }
    }
}
