package com.linuxlingo.app.data

import com.linuxlingo.app.BuildConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SequentialProgressionTest {

    @Test
    fun testInitialStateOnlyFirstLessonOfFirstModuleIsUnlocked() {
        val initialProgress = UserProgress()

        // Module 1, Lesson 1 must be unlocked
        assertTrue("Module 1, Lesson 1 must be unlocked for beginners",
            ProgressRepository.isLessonUnlocked("basic_intro_1", initialProgress))

        // Module 1, Lesson 2 must be locked
        assertFalse("Module 1, Lesson 2 must be locked initially",
            ProgressRepository.isLessonUnlocked("basic_intro_2", initialProgress))

        // Module 2, Lesson 1 must be locked!
        assertFalse("Module 2, Lesson 1 must NOT be unlocked without completing Module 1",
            ProgressRepository.isLessonUnlocked(CourseLevelBasic.level.units[1].lessons.first().id, initialProgress))

        // Module 5, Lesson 1 must be locked!
        assertFalse("Module 5, Lesson 1 must NOT be unlocked without completing previous modules",
            ProgressRepository.isLessonUnlocked(CourseLevelBasic.level.units[3].lessons.first().id, initialProgress))

        // Module 10, Lesson 1 must be locked!
        assertFalse("Module 10, Lesson 1 must be locked initially",
            ProgressRepository.isLessonUnlocked(CourseLevelBasicExtendedPart1.units.first().lessons.first().id, initialProgress))

        // Module 16 Checkpoint must be locked
        assertFalse("Checkpoint must be locked initially",
            ProgressRepository.isLessonUnlocked("checkpoint_basic", initialProgress))
    }

    @Test
    fun testCompletingLessonUnlocksExactlyTheNextLesson() {
        // User completes lesson 1
        val progress1 = UserProgress(completedLessons = setOf("basic_intro_1"))

        // Lesson 1 is still playable/reviewable
        assertTrue("Completed lesson 1 should remain unlocked",
            ProgressRepository.isLessonUnlocked("basic_intro_1", progress1))

        // Lesson 2 is now unlocked!
        assertTrue("Lesson 2 must unlock after completing lesson 1",
            ProgressRepository.isLessonUnlocked("basic_intro_2", progress1))

        // Lesson 3 is still locked
        assertFalse("Lesson 3 must remain locked until lesson 2 is done",
            ProgressRepository.isLessonUnlocked("basic_intro_3", progress1))

        // Module 2, Lesson 1 is STILL locked!
        assertFalse("Module 2, Lesson 1 must remain locked",
            ProgressRepository.isLessonUnlocked(CourseLevelBasic.level.units[1].lessons.first().id, progress1))
    }

    @Test
    fun testCompletingModule1UnlocksFirstLessonOfModule2() {
        val module1Lessons = CourseLevelBasic.level.units.first().lessons.map { it.id }.toSet()
        val progressModule1Done = UserProgress(completedLessons = module1Lessons)

        val module2Lesson1 = CourseLevelBasic.level.units[1].lessons.first().id
        val module2Lesson2 = CourseLevelBasic.level.units[1].lessons[1].id
        val module3Lesson1 = CourseLevelBasic.level.units[2].lessons.first().id

        // Module 2, Lesson 1 must now be unlocked!
        assertTrue("Module 2, Lesson 1 ($module2Lesson1) must unlock once Module 1 is finished",
            ProgressRepository.isLessonUnlocked(module2Lesson1, progressModule1Done))

        // Module 2, Lesson 2 must still be locked
        assertFalse("Module 2, Lesson 2 must remain locked until $module2Lesson1 is finished",
            ProgressRepository.isLessonUnlocked(module2Lesson2, progressModule1Done))

        // Module 3, Lesson 1 must still be locked
        assertFalse("Module 3, Lesson 1 must remain locked",
            ProgressRepository.isLessonUnlocked(module3Lesson1, progressModule1Done))
    }

    @Test
    fun testCheckpointUnlocksOnlyAfterAllRegularLessonsAreCompleted() {
        val basicLevel = CourseLevelBasic.level
        val regularLessonIds = basicLevel.allLessons.filter { it.type != LessonType.CHECKPOINT }.map { it.id }.toSet()

        // 98 completed (1 missing)
        val almostDone = UserProgress(completedLessons = regularLessonIds.drop(1).toSet())
        assertFalse("Checkpoint must be locked if even 1 regular lesson is missing",
            ProgressRepository.isLessonUnlocked("checkpoint_basic", almostDone))

        // All 99 regular lessons completed
        val allRegularDone = UserProgress(completedLessons = regularLessonIds)
        assertTrue("Checkpoint must unlock when all 99 regular lessons are finished",
            ProgressRepository.isLessonUnlocked("checkpoint_basic", allRegularDone))
    }

    @Test
    fun testOwnerTokenInfiniteLives() {
        org.junit.Assume.assumeTrue("Sin owner.token en local.properties", BuildConfig.OWNER_TOKEN.isNotEmpty())
        val ownerProgress = UserProgress(username = BuildConfig.OWNER_TOKEN)
        assertTrue("Owner token must activate owner status", ownerProgress.isOwnerTokenActive)
        org.junit.Assert.assertEquals("Owner should have 0 ms wait for hearts", 0L, ownerProgress.millisUntilNextHeart())

        val ownerLower = UserProgress(username = BuildConfig.OWNER_TOKEN.lowercase())
        assertTrue("Token must be case-insensitive", ownerLower.isOwnerTokenActive)

        val standardUser = UserProgress(username = "StandardStudent")
        assertFalse("Standard username should not activate owner status", standardUser.isOwnerTokenActive)
    }

    @Test
    fun testIntroQuestionsCorruptionsAreFixed() {
        // Test basic_intro_3 (Ctrl+Z)
        val l3 = CourseData.getLessonById("basic_intro_3")
        org.junit.Assert.assertNotNull("basic_intro_3 must exist", l3)
        val ctrlZQ = l3!!.questions.find { it.fillFlagPrefix.contains("Ctrl+") || it.text.contains("fondo") }
        org.junit.Assert.assertNotNull("Ctrl+ question must exist", ctrlZQ)
        assertTrue("Ctrl+ answer must accept Z", ctrlZQ!!.acceptedCommands.any { it.equals("Z", ignoreCase = true) })
        assertFalse("Ctrl+ question must NOT have dpkg", ctrlZQ.acceptedCommands.any { it.contains("dpkg") })

        // Test basic_intro_4 (export APP=production)
        val l4 = CourseData.getLessonById("basic_intro_4")
        org.junit.Assert.assertNotNull("basic_intro_4 must exist", l4)
        val appQ = l4!!.questions.find { it.text.contains("APP") && it.text.contains("production") }
        org.junit.Assert.assertNotNull("export APP question must exist", appQ)
        assertTrue("Must accept export APP=production", appQ!!.acceptedCommands.contains("export APP=production"))
        assertFalse("Must NOT contain dpkg in acceptedCommands", appQ.acceptedCommands.any { it.contains("dpkg") })
    }

    @Test
    fun testCreatorRecordingModeFreeNavigation() {
        val recordingProgress = UserProgress(
            username = BuildConfig.OWNER_TOKEN,
            devUnlockAllLessons = true,
            devUnlockAllLevels = true
        )

        // All lessons are immediately unlocked for video recording
        assertTrue("Lesson 50 must be unlocked in Recording Mode",
            ProgressRepository.isLessonUnlocked("checkpoint_master", recordingProgress))

        assertTrue("Checkpoint must be unlocked in Recording Mode",
            ProgressRepository.isLessonUnlocked("checkpoint_basic", recordingProgress))

        // All levels unlocked
        assertTrue("Intermediate must be unlocked for creator",
            ProgressRepository.isLevelUnlocked(CourseData.LEVEL_INTERMEDIATE, recordingProgress))
        assertTrue("Advanced must be unlocked for creator",
            ProgressRepository.isLevelUnlocked(CourseData.LEVEL_ADVANCED, recordingProgress))
    }
}
