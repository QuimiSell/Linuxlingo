package com.linuxlingo.app.data

enum class LessonType {
    REGULAR,
    CHECKPOINT
}

data class Lesson(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val questions: List<Question>,
    val type: LessonType = LessonType.REGULAR
)

data class CourseUnit(
    val id: String,
    val title: String,
    val emoji: String,
    val description: String = "",
    val lessons: List<Lesson>
)

data class CourseLevel(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val units: List<CourseUnit>
) {
    val allLessons: List<Lesson> get() = units.flatMap { it.lessons }
}
