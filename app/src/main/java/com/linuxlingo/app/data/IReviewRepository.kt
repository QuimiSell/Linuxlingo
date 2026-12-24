package com.linuxlingo.app.data

/**
 * Interface for spaced repetition review tracking.
 * Complies with Dependency Inversion Principle (DIP).
 */
interface IReviewRepository {
    /** Olvida lo repasado en memoria, tras borrar el almacenamiento. */
    fun clearCache()
    fun getReviewItem(questionId: String): ReviewItem?
    fun recordWrong(questionId: String)
    fun recordCorrect(questionId: String)
    fun getDueQuestionIds(allQuestionIds: List<String>): List<String>
    fun getDueCount(allQuestionIds: List<String>): Int
    fun getQuestionById(questionId: String): Question?
}
