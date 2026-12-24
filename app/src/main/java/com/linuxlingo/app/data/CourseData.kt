package com.linuxlingo.app.data

object CourseData {
    const val LEVEL_BASIC = "level_basic"
    const val LEVEL_INTERMEDIATE = "level_intermediate"
    const val LEVEL_ADVANCED = "level_advanced"
    const val LEVEL_EXPERT = "level_expert"
    const val LEVEL_MASTER = "level_master"
    const val CHECKPOINT_BASIC = "checkpoint_basic"
    const val CHECKPOINT_INTERMEDIATE = "checkpoint_intermediate"
    const val CHECKPOINT_ADVANCED = "checkpoint_advanced"
    const val CHECKPOINT_EXPERT = "checkpoint_expert"
    const val CHECKPOINT_MASTER = "checkpoint_master"

    val levels = listOf(
        CourseLevelBasic.level,
        CourseLevelIntermediate.level,
        CourseLevelAdvanced.level,
        CourseLevelExpert.level,
        CourseLevelMaster.level
    )
    val units get() = levels.flatMap { it.units } // backward compat

    // --- Big O Optimizations: O(1) indexed lookups and memoized collections ---
    private val allLessonsList: List<Lesson> by lazy { levels.flatMap { it.allLessons } }
    private val lessonMap: Map<String, Lesson> by lazy { allLessonsList.associateBy { it.id } }
    private val levelMap: Map<String, CourseLevel> by lazy { levels.associateBy { it.id } }
    private val lessonToLevelMap: Map<String, CourseLevel> by lazy {
        buildMap {
            levels.forEach { lvl ->
                lvl.allLessons.forEach { lesson ->
                    put(lesson.id, lvl)
                }
            }
        }
    }
    private val lessonIndexMap: Map<String, Int> by lazy {
        allLessonsList.mapIndexed { index, lesson -> lesson.id to index }.toMap()
    }
    private val questionMap: Map<String, Question> by lazy {
        allLessonsList.flatMap { it.questions }.associateBy { it.id }
    }

    /** O(1) time complexity lesson retrieval */
    fun getLessonById(id: String): Lesson? = lessonMap[id]

    /** O(1) time complexity memoized list of all lessons */
    fun getAllLessons(): List<Lesson> = allLessonsList

    /** O(1) time complexity level retrieval */
    fun getLevelById(id: String): CourseLevel? = levelMap[id]

    /** O(1) time complexity level resolution for a lesson */
    fun getLevelForLesson(lessonId: String): CourseLevel? = lessonToLevelMap[lessonId]

    /** O(1) time complexity global index lookup */
    fun getLessonIndex(lessonId: String): Int = lessonIndexMap[lessonId] ?: -1

    /** O(1) time complexity single question retrieval */
    fun getQuestionById(questionId: String): Question? = questionMap[questionId]

    /** O(1) time complexity next sequential lesson resolution */
    fun getNextLessonId(currentLessonId: String): String? {
        val idx = getLessonIndex(currentLessonId)
        if (idx < 0 || idx >= allLessonsList.size - 1) return null
        return allLessonsList[idx + 1].id
    }

    /** O(1) time complexity checkpoint check */
    fun isCheckpoint(lessonId: String): Boolean = getLessonById(lessonId)?.type == LessonType.CHECKPOINT

    /** O(N) where N is lessons in level (~20), avoiding full tree scans */
    fun isLevelComplete(levelId: String, completed: Set<String>): Boolean {
        val level = getLevelById(levelId) ?: return false
        if (level.allLessons.isEmpty()) return false
        return level.allLessons.all { it.id in completed }
    }
}
