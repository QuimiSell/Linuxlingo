package com.linuxlingo.app.data

import org.junit.Assert.*
import org.junit.Test

class CourseDataIntegrityTest {

    @Test
    fun testAllLessonsAndQuestionsIntegrity() {
        val basicLessons = CourseLevelBasic.level.allLessons
        println("Auditing Level Basic: ${basicLessons.size} lessons...")
        assertEquals("Level Basic must have exactly 100 lessons by itself", 100, basicLessons.size)

        val allLessons = CourseData.getAllLessons()
        println("Auditing ${allLessons.size} lessons across full curriculum...")
        assertTrue("Total course must have at least 100 lessons", allLessons.size >= 100)

        val seenLessonIds = mutableSetOf<String>()
        val seenQuestionIds = mutableSetOf<String>()
        val errors = mutableListOf<String>()

        allLessons.forEach { lesson ->
            if (!seenLessonIds.add(lesson.id)) {
                errors.add("Duplicate lesson ID found: ${lesson.id}")
            }
            assertTrue("Lesson ${lesson.id} has blank title", lesson.title.isNotBlank())
            assertTrue("Lesson ${lesson.id} has no questions", lesson.questions.isNotEmpty())

            lesson.questions.forEach { q ->
                if (!seenQuestionIds.add(q.id)) {
                    errors.add("Duplicate question ID found: ${q.id} in lesson ${lesson.id}")
                }
                when (q.type) {
                    QuestionType.MULTIPLE_CHOICE,
                    QuestionType.PREDICT_OUTPUT,
                    QuestionType.MATCH_COMMAND -> {
                        if (q.options.isEmpty()) {
                            errors.add("Question ${q.id} in lesson ${lesson.id} has empty options")
                        } else {
                            val correctCount = q.options.count { it.isCorrect }
                            if (correctCount != 1) {
                                errors.add("Question ${q.id} ('${q.text}') in lesson ${lesson.id} has $correctCount correct options (expected exactly 1)")
                            }
                        }
                    }
                    QuestionType.TYPE_COMMAND -> {
                        if (q.acceptedCommands.isEmpty()) {
                            errors.add("TYPE_COMMAND ${q.id} in lesson ${lesson.id} has no acceptedCommands")
                        }
                    }
                    QuestionType.FILL_FLAG -> {
                        if (q.acceptedCommands.isEmpty()) {
                            errors.add("FILL_FLAG ${q.id} in lesson ${lesson.id} has no acceptedCommands")
                        }
                        if (q.fillFlagPrefix.isBlank()) {
                            errors.add("FILL_FLAG ${q.id} in lesson ${lesson.id} has blank fillFlagPrefix")
                        }
                    }
                    QuestionType.ASSEMBLE_COMMAND -> {
                        if (q.assembleTokens.isEmpty() && q.acceptedCommands.isEmpty()) {
                            errors.add("ASSEMBLE_COMMAND ${q.id} in lesson ${lesson.id} has empty tokens and acceptedCommands")
                        }
                    }
                    QuestionType.THEORY -> {
                        if (q.text.isBlank() && q.theoryTitle.isBlank()) {
                            errors.add("THEORY ${q.id} in lesson ${lesson.id} has blank title and text")
                        }
                    }
                }
            }
        }

        if (errors.isNotEmpty()) {
            println("=== INTEGRITY AUDIT FOUND ${errors.size} ISSUES ===")
            errors.take(25).forEach { println(" - $it") }
            fail("Course integrity audit failed with ${errors.size} errors:\n" + errors.joinToString("\n"))
        } else {
            println("=== PERFECT: All ${allLessons.size} lessons and ${seenQuestionIds.size} questions passed validation! ===")
        }
    }
}
