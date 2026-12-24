package com.linuxlingo.app.data

import java.time.LocalDate

/**
 * Reglas puras de XP, racha y logros. No tocan almacenamiento, así que se prueban en la JVM.
 */
object ProgressRules {

    fun levelFor(xp: Int): Int = xp / ProgressRepository.XP_PER_LEVEL + 1

    /** Repetir una lección ya completada da un tercio del XP. */
    fun lessonXp(reward: Int, firstTime: Boolean): Int =
        if (firstTime) reward else (reward / 3).coerceAtLeast(3)

    /** Repetir una misión ya resuelta da un cuarto del XP. */
    fun missionXp(reward: Int, firstTime: Boolean): Int =
        if (firstTime) reward else (reward / 4).coerceAtLeast(5)

    fun nextStreak(streak: Int, lastActivityDate: String, today: LocalDate): Int = when (lastActivityDate) {
        today.toString() -> streak.coerceAtLeast(1)
        today.minusDays(1).toString() -> streak + 1
        else -> 1
    }

    /** Racha que sigue viva hoy: si ayer no hubo actividad, ya se perdió. */
    fun activeStreak(streak: Int, lastActivityDate: String, today: LocalDate): Int =
        if (lastActivityDate == today.toString() || lastActivityDate == today.minusDays(1).toString()) streak else 0

    fun dailyXp(dailyXp: Int, dailyXpDate: String, today: LocalDate): Int =
        if (dailyXpDate == today.toString()) dailyXp else 0

    data class Awards(val newAchievements: Set<String>, val xp: Int, val level: Int)

    /**
     * Logros que [progress] merece y aún no tiene, con el XP resultante. Repite hasta estabilizarse,
     * porque el XP de un logro puede subir de nivel y desbloquear otro.
     */
    fun award(progress: UserProgress): Awards {
        val earned = progress.achievements.toMutableSet()
        var xp = progress.xp
        do {
            val fresh = deservedAchievements(progress, levelFor(xp)) - earned
            earned += fresh
            xp += fresh.sumOf { Achievements.byId(it)?.xpBonus ?: 0 }
        } while (fresh.isNotEmpty())
        return Awards(earned - progress.achievements, xp, levelFor(xp))
    }

    private fun deservedAchievements(p: UserProgress, level: Int): Set<String> = buildSet {
        val done = p.completedLessons
        if (done.isNotEmpty()) add("first_lesson")
        if (p.streak >= 3) add("streak_3")
        if (p.streak >= 7) add("streak_7")
        if (p.streak >= 30) add("streak_30")
        if (level >= 5) add("level_5")
        if (level >= 10) add("level_10")
        if (p.dailyXp >= ProgressRepository.DAILY_XP_GOAL) add("daily_goal")
        if (p.correctCommands >= 25) add("commands_25")
        if (p.correctCommands >= 75) add("commands_75")
        if (p.lessonCrowns.values.count { it >= ProgressRepository.MAX_CROWNS } >= 10) add("crowns_10")
        if (p.perfectLessons >= 5) add("perfect_5")
        if (CourseData.CHECKPOINT_BASIC in done) add("checkpoint_1")
        if (CourseData.isLevelComplete(CourseData.LEVEL_BASIC, done)) add("basic_done")
        if (CourseData.CHECKPOINT_INTERMEDIATE in done) add("checkpoint_2")
        if (CourseData.isLevelComplete(CourseData.LEVEL_INTERMEDIATE, done)) add("inter_done")
        if (CourseData.CHECKPOINT_ADVANCED in done) add("checkpoint_3")
        if (CourseData.isLevelComplete(CourseData.LEVEL_ADVANCED, done)) add("advanced_done")
        if (CourseData.CHECKPOINT_EXPERT in done) add("expert_done")
        if (CourseData.isLevelComplete(CourseData.LEVEL_EXPERT, done)) add("linux_master")
        if (p.completedMissions.isNotEmpty()) add("mission_first")
        if (p.completedMissions.size >= 3) add("missions_3")
        if (p.completedMissions.size >= SysAdminMissions.allMissions.size) add("missions_all")
    }
}
