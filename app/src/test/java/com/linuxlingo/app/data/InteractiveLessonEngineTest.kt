package com.linuxlingo.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InteractiveLessonEngineTest {

    @Test
    fun testEnhanceLessonAddsTheoryCards() {
        val rawLesson = CourseData.getLessonById("basic_intro_1")
        assertNotNull("Lesson basic_intro_1 should exist", rawLesson)

        val enhanced = InteractiveLessonEngine.enhanceLesson(rawLesson!!)

        // Check that enhanced lesson has more questions due to injected theory cards
        assertTrue("Enhanced lesson should have more steps than raw", enhanced.questions.size > rawLesson.questions.size)

        // First question should be an interactive micro-theory card
        val firstStep = enhanced.questions.first()
        assertEquals("First step must be THEORY", QuestionType.THEORY, firstStep.type)
        assertTrue("Theory title must not be blank", firstStep.theoryTitle.isNotBlank())
        assertTrue("Theory concept must not be blank", firstStep.theoryConcept.isNotBlank())
        assertTrue("Theory tip must not be blank", firstStep.theoryTip.isNotBlank())
    }

    @Test
    fun testEnhanceLessonCreatesAssembleCommandExercises() {
        val rawLesson = CourseData.getLessonById("basic_intro_1")
        assertNotNull(rawLesson)

        val enhanced = InteractiveLessonEngine.enhanceLesson(rawLesson!!)
        val assembleQuestions = enhanced.questions.filter { it.type == QuestionType.ASSEMBLE_COMMAND }

        assertTrue("Enhanced lesson should have at least one ASSEMBLE_COMMAND exercise", assembleQuestions.isNotEmpty())

        val sample = assembleQuestions.first()
        assertTrue("Assemble question should have correct tokens", sample.assembleTokens.isNotEmpty())
        assertTrue("Assemble question should have distractor tokens", sample.distractorTokens.isNotEmpty())

        // Ensure distractors don't overlap with correct tokens
        sample.distractorTokens.forEach { distractor ->
            assertFalse("Distractor should not be in correct tokens", sample.assembleTokens.contains(distractor))
        }
    }

    @Test
    fun testDoesNotDoubleEnhance() {
        val rawLesson = CourseData.getLessonById("basic_nav_pwd") ?: CourseData.getAllLessons().first()
        val enhancedOnce = InteractiveLessonEngine.enhanceLesson(rawLesson)
        val enhancedTwice = InteractiveLessonEngine.enhanceLesson(enhancedOnce)

        assertEquals("Enhancing twice should be idempotent", enhancedOnce.questions.size, enhancedTwice.questions.size)
    }

    @Test
    fun testAllLevelsCanBeEnhancedCleanly() {
        val allLessons = CourseData.getAllLessons()
        assertTrue("Course should have expanded lessons (>= 80)", allLessons.size >= 80)

        allLessons.forEach { lesson ->
            val enhanced = InteractiveLessonEngine.enhanceLesson(lesson)
            assertTrue("Lesson ${lesson.id} should have steps", enhanced.questions.isNotEmpty())
            assertTrue("Lesson ${lesson.id} should have theory", enhanced.questions.any { it.type == QuestionType.THEORY })
        }
    }

    @Test
    fun testIntermediateAdvancedExpertTheoriesExist() {
        val testIds = listOf(
            "inter_pipes_1", "inter_editors_2", "inter_compress_1",
            "adv_bash_1", "adv_systemd_1", "adv_docker_1",
            "expert_sec_1", "expert_k8s_2", "expert_ansible_2"
        )
        testIds.forEach { id ->
            val raw = CourseData.getLessonById(id)
            assertNotNull("Lesson $id must exist", raw)
            val enhanced = InteractiveLessonEngine.enhanceLesson(raw!!)
            val first = enhanced.questions.first()
            assertEquals("First step must be THEORY for $id", QuestionType.THEORY, first.type)
            assertTrue("Title must not be generic for $id", first.theoryTitle.isNotBlank())
            assertTrue("Tip must not be blank for $id", first.theoryTip.isNotBlank())
        }
    }
}
