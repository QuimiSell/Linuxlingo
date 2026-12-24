package com.linuxlingo.app.data

import android.content.Context
import com.linuxlingo.app.security.AppSecurity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap

data class ReviewItem(
    val questionId: String,
    val easeFactor: Double,
    val nextReviewDate: String,
    val timesWrong: Int,
    val intervalDays: Int
)

class ReviewRepository(context: Context) : IReviewRepository {

    companion object {
        private const val KEY_PREFIX = "review_"
        private const val MIN_EASE = 1.3
        private const val DEFAULT_EASE = 2.5
    }

    private val prefs = AppSecurity.getEncryptedPreferences(context)
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val inMemoryCache = ConcurrentHashMap<String, ReviewItem>()
    @Volatile
    private var isCacheInitialized = false

    private fun ensureCacheInitialized() {
        if (!isCacheInitialized) {
            synchronized(this) {
                if (!isCacheInitialized) {
                    try {
                        val allEntries = prefs.all
                        allEntries.forEach { (key, value) ->
                            if (key.startsWith(KEY_PREFIX) && value is String) {
                                val qId = key.removePrefix(KEY_PREFIX)
                                parseReviewItem(qId, value)?.let { item ->
                                    inMemoryCache[qId] = item
                                }
                            }
                        }
                    } catch (_: Exception) {
                        // Fallback seguro si SharedPreferences lanza excepción temporal
                    }
                    isCacheInitialized = true
                }
            }
        }
    }

    private fun parseReviewItem(questionId: String, raw: String): ReviewItem? {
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

    private fun today() = LocalDate.now().format(dateFormatter)

    override fun clearCache() = inMemoryCache.clear()

    override fun getReviewItem(questionId: String): ReviewItem? {
        ensureCacheInitialized()
        return inMemoryCache[questionId]
    }

    override fun recordWrong(questionId: String) {
        ensureCacheInitialized()
        val existing = getReviewItem(questionId)
        val ease = ((existing?.easeFactor ?: DEFAULT_EASE) - 0.2).coerceAtLeast(MIN_EASE)
        val timesWrong = (existing?.timesWrong ?: 0) + 1
        save(questionId, ease, today(), timesWrong, 1)
    }

    override fun recordCorrect(questionId: String) {
        ensureCacheInitialized()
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
        val item = ReviewItem(
            questionId = questionId,
            easeFactor = ease,
            nextReviewDate = nextDate,
            timesWrong = timesWrong,
            intervalDays = interval
        )
        inMemoryCache[questionId] = item
        try {
            prefs.edit()
                .putString("$KEY_PREFIX$questionId", "$ease|$nextDate|$timesWrong|$interval")
                .apply()
        } catch (_: Exception) {
            // Error de escritura asíncrona no bloquea la UI ni memoria
        }
    }

    /**
     * Big O Optimization:
     * - O(1) in-memory cache lookup. Zero disk and zero cryptographic latency on UI frames.
     * - O(K log K) where K is only the reviewed questions count (<= 30) instead of O(Q * 1.5s) course questions scan.
     */
    override fun getDueQuestionIds(allQuestionIds: List<String>): List<String> {
        ensureCacheInitialized()
        val today = LocalDate.now()
        val validIdsSet = allQuestionIds.toHashSet()
        return inMemoryCache.values
            .filter { item ->
                item.questionId in validIdsSet && runCatching {
                    val reviewDate = LocalDate.parse(item.nextReviewDate, dateFormatter)
                    !reviewDate.isAfter(today)
                }.getOrDefault(false)
            }
            .sortedByDescending { it.timesWrong }
            .map { it.questionId }
    }

    override fun getDueCount(allQuestionIds: List<String>): Int {
        ensureCacheInitialized()
        val today = LocalDate.now()
        val validIdsSet = allQuestionIds.toHashSet()
        return inMemoryCache.values.count { item ->
            item.questionId in validIdsSet && runCatching {
                val reviewDate = LocalDate.parse(item.nextReviewDate, dateFormatter)
                !reviewDate.isAfter(today)
            }.getOrDefault(false)
        }
    }

    /**
     * Big O Optimization: O(1) hash map lookup instead of O(N * Q) full course flattening.
     */
    override fun getQuestionById(questionId: String): Question? =
        CourseData.getQuestionById(questionId)
}
