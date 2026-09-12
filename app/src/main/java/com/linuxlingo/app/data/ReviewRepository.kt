package com.linuxlingo.app.data

import android.content.Context
import com.linuxlingo.app.security.AppSecurity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
data class ReviewItem(
    val questionId: String,
    val easeFactor: Double,
    val nextReviewDate: String,
    val timesWrong: Int,
    val intervalDays: Int
)

class ReviewRepository(context: Context) {

    companion object {
        private const val KEY_PREFIX = "review_"
        private const val MIN_EASE = 1.3
        private const val DEFAULT_EASE = 2.5
    }

    private val prefs = AppSecurity.createEncryptedPreferences(context)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    private fun today() = LocalDate.now().format(dateFormatter)

    fun getReviewItem(questionId: String): ReviewItem? {
        val raw = prefs.getString("$KEY_PREFIX$questionId", null) ?: return null
        val parts = raw.split("|")
        if (parts.size < 4) return null
        return ReviewItem(
            questionId = questionId,
            easeFactor = parts[0].toDoubleOrNull() ?: DEFAULT_EASE,
            nextReviewDate = parts[1],
            timesWrong = parts[2].toIntOrNull() ?: 0,
            intervalDays = parts[3].toIntOrNull() ?: 1
        )
    }

    fun recordWrong(questionId: String) {
        val existing = getReviewItem(questionId)
        val ease = ((existing?.easeFactor ?: DEFAULT_EASE) - 0.2).coerceAtLeast(MIN_EASE)
        val timesWrong = (existing?.timesWrong ?: 0) + 1
        save(questionId, ease, today(), timesWrong, 1)
    }

    fun recordCorrect(questionId: String) {
        val existing = getReviewItem(questionId)
        val ease = ((existing?.easeFactor ?: DEFAULT_EASE) + 0.1).coerceAtMost(3.0)
        val oldInterval = existing?.intervalDays ?: 1
        val newInterval = when {
            existing == null -> 1
            oldInterval == 1 -> 3
            else -> (oldInterval * ease).toInt().coerceAtLeast(1)
        }
        val nextDate = LocalDate.now().plusDays(newInterval.toLong()).format(dateFormatter)
        save(questionId, ease, nextDate, existing?.timesWrong ?: 0, newInterval)
    }

    private fun save(questionId: String, ease: Double, nextDate: String, timesWrong: Int, interval: Int) {
        prefs.edit()
            .putString("$KEY_PREFIX$questionId", "$ease|$nextDate|$timesWrong|$interval")
            .apply()
    }

    fun getDueQuestionIds(allQuestionIds: List<String>): List<String> {
        val today = LocalDate.now()
        return allQuestionIds.filter { id ->
            val item = getReviewItem(id) ?: return@filter false
            val reviewDate = LocalDate.parse(item.nextReviewDate, dateFormatter)
            !reviewDate.isAfter(today)
        }.sortedBy { id ->
            getReviewItem(id)?.timesWrong ?: 0
        }.reversed()
    }

    fun getDueCount(allQuestionIds: List<String>): Int = getDueQuestionIds(allQuestionIds).size

    fun getQuestionById(questionId: String): Question? =
        CourseData.getAllLessons()
            .flatMap { it.questions }
            .find { it.id == questionId }
}
