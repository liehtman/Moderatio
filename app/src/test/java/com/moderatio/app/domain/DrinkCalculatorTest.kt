package com.moderatio.app.domain

import com.moderatio.app.domain.model.DrinkLog
import com.moderatio.app.domain.model.DrinkingSession
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class DrinkCalculatorTest {

    private val calculator = DrinkCalculator()

    private val baseTime = Instant.parse("2024-01-01T18:00:00Z")

    private fun log(
        volumeMl: Double = 40.0,
        abvPercent: Double = 40.0,
        caloriesPerServing: Double = 97.0,
        quantity: Int = 1,
        name: String = "Test Drink",
    ) = DrinkLog(
        sessionId = 1,
        drinkOptionId = 1,
        drinkOptionName = name,
        volumeMl = volumeMl,
        abvPercent = abvPercent,
        caloriesPerServing = caloriesPerServing,
        quantity = quantity,
        loggedAt = baseTime,
    )

    @Test
    fun `alcoholGrams for a standard 40ml whiskey shot`() {
        val result = calculator.alcoholGrams(log(volumeMl = 40.0, abvPercent = 40.0))
        // 40 * 0.40 * 0.789 = 12.624
        assertEquals(12.624, result, 0.001)
    }

    @Test
    fun `alcoholGrams for a 330ml beer at 5 percent`() {
        val result = calculator.alcoholGrams(log(volumeMl = 330.0, abvPercent = 5.0))
        // 330 * 0.05 * 0.789 = 13.0185
        assertEquals(13.0185, result, 0.001)
    }

    @Test
    fun `alcoholGrams scales with quantity`() {
        val single = calculator.alcoholGrams(log(quantity = 1))
        val triple = calculator.alcoholGrams(log(quantity = 3))
        assertEquals(single * 3, triple, 0.001)
    }

    @Test
    fun `calories returns caloriesPerServing times quantity`() {
        val result = calculator.calories(log(caloriesPerServing = 142.0, quantity = 2))
        assertEquals(284.0, result, 0.001)
    }

    @Test
    fun `analyze computes correct totals for session`() {
        val session = DrinkingSession(
            id = 1,
            startTime = baseTime,
            endTime = baseTime.plusSeconds(3600 * 4), // 4 hours
            logs = listOf(
                log(volumeMl = 40.0, abvPercent = 40.0, caloriesPerServing = 97.0, quantity = 2, name = "Whiskey"),
                log(volumeMl = 330.0, abvPercent = 5.0, caloriesPerServing = 142.0, quantity = 1, name = "Beer"),
            ),
        )

        val summary = calculator.analyze(session)

        // Whiskey: 40 * 0.40 * 0.789 * 2 = 25.248g alcohol, 97 * 2 = 194 cal
        // Beer: 330 * 0.05 * 0.789 * 1 = 13.0185g alcohol, 142 cal
        assertEquals(38.2665, summary.totalAlcoholGrams, 0.001)
        assertEquals(336.0, summary.totalCalories, 0.001)
        assertEquals(38.2665 / 10.0, summary.standardDrinks, 0.001)
        assertEquals(240, summary.durationMinutes)
        assertEquals(2, summary.drinkBreakdown.size)
    }

    @Test
    fun `analyze handles empty session`() {
        val session = DrinkingSession(
            id = 1,
            startTime = baseTime,
            endTime = baseTime.plusSeconds(3600),
            logs = emptyList(),
        )

        val summary = calculator.analyze(session)
        assertEquals(0.0, summary.totalAlcoholGrams, 0.001)
        assertEquals(0.0, summary.totalCalories, 0.001)
        assertEquals(0.0, summary.standardDrinks, 0.001)
    }
}
