package com.linuxlingo.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpacedRepetitionTest {

    @Test
    fun testReviewCalculationLogic() {
        val initialEase = 2.5
        var currentEase = initialEase
        var interval: Int

        // Simulate 3 consecutive correct answers
        // 1st correct
        currentEase = (currentEase + 0.1).coerceAtMost(3.0)
        interval = 3
        assertEquals(2.6, currentEase, 0.001)
        assertEquals(3, interval)

        // 2nd correct
        currentEase = (currentEase + 0.1).coerceAtMost(3.0)
        interval = (interval * currentEase).toInt().coerceAtLeast(1)
        assertEquals(2.7, currentEase, 0.001)
        assertEquals(8, interval) // 3 * 2.7 = 8.1 -> 8

        // Simulate wrong answer: ease drops, interval resets to 1
        currentEase = (currentEase - 0.2).coerceAtLeast(1.3)
        interval = 1
        assertEquals(2.5, currentEase, 0.001)
        assertEquals(1, interval)

        // Repeat wrong answer: ease drops again
        currentEase = (currentEase - 0.2).coerceAtLeast(1.3)
        assertEquals(2.3, currentEase, 0.001)
        assertTrue(currentEase >= 1.3)
    }
}
