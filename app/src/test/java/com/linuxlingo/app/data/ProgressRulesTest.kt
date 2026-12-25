package com.linuxlingo.app.data

import com.linuxlingo.app.engine.terminal.VirtualLinuxEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProgressRulesTest {
    private val today = LocalDate.of(2026, 3, 1)

    @Test
    fun unlockingAnAchievementAddsItsBonusOnTopOfTheXpJustEarned() {
        val awards = ProgressRules.award(UserProgress(xp = 95, completedLessons = setOf("basic_intro_1")))
        assertEquals(setOf("first_lesson"), awards.newAchievements)
        assertEquals(105, awards.xp)
        assertEquals(2, awards.level)
    }

    @Test
    fun achievementBonusCanUnlockTheNextLevelAchievement() {
        // 395 + 10 (primer paso) = 405 XP, nivel 5, que a su vez da +25
        val awards = ProgressRules.award(UserProgress(xp = 395, completedLessons = setOf("basic_intro_1")))
        assertEquals(setOf("first_lesson", "level_5"), awards.newAchievements)
        assertEquals(430, awards.xp)
    }

    @Test
    fun ownedAchievementsAreNotAwardedTwice() {
        val awards = ProgressRules.award(
            UserProgress(xp = 50, completedLessons = setOf("basic_intro_1"), achievements = setOf("first_lesson"))
        )
        assertTrue(awards.newAchievements.isEmpty())
        assertEquals(50, awards.xp)
    }

    @Test
    fun emptyOrOrdinaryNamesAreNeverTheOwner() {
        listOf("", "   ", "Linux Learner").forEach { assertFalse(ProgressRepository.isOwner(it)) }
    }

    @Test
    fun dailyXpFromAnotherDayDoesNotCountToday() {
        assertEquals(40, ProgressRules.dailyXp(40, "2026-03-01", today))
        assertEquals(0, ProgressRules.dailyXp(40, "2026-02-28", today))
    }

    @Test
    fun streakGrowsOnConsecutiveDaysAndExpiresAfterAGap() {
        assertEquals(5, ProgressRules.nextStreak(4, "2026-02-28", today))
        assertEquals(4, ProgressRules.nextStreak(4, "2026-03-01", today))
        assertEquals(1, ProgressRules.nextStreak(4, "2026-02-26", today))
        assertEquals(4, ProgressRules.activeStreak(4, "2026-02-28", today))
        assertEquals(0, ProgressRules.activeStreak(4, "2026-02-27", today))
    }

    @Test
    fun diskMissionAcceptsEmptyingTheLog() {
        val mission = SysAdminMissions.getById("mission_disk_full")!!
        val engine = VirtualLinuxEngine()
        mission.setup(engine)
        assertFalse(mission.isResolved(engine))
        engine.execute("echo '' | sudo tee /var/log/crash_dump.log")
        assertTrue(mission.isResolved(engine))
    }
}
