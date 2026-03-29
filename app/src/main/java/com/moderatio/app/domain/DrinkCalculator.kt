package com.moderatio.app.domain

import com.moderatio.app.domain.model.AnalysisSummary
import com.moderatio.app.domain.model.DrinkBreakdownItem
import com.moderatio.app.domain.model.DrinkLog
import com.moderatio.app.domain.model.DrinkingSession
import java.time.Duration

/**
 * Pure calculation logic for alcohol and calorie analysis.
 * Stateless — trivially unit-testable.
 */
class DrinkCalculator {

    companion object {
        /** Density of ethanol in g/mL. */
        const val ETHANOL_DENSITY = 0.789

        /** Grams of pure alcohol in one WHO standard drink. */
        const val STANDARD_DRINK_GRAMS = 10.0
    }

    /** Grams of pure alcohol for a single drink log entry. */
    fun alcoholGrams(log: DrinkLog): Double =
        log.volumeMl * (log.abvPercent / 100.0) * ETHANOL_DENSITY * log.quantity

    /** Total calories for a single drink log entry. */
    fun calories(log: DrinkLog): Double =
        log.caloriesPerServing * log.quantity

    /** Build a full analysis summary for a session. */
    fun analyze(session: DrinkingSession): AnalysisSummary {
        val breakdown = session.logs.map { log ->
            DrinkBreakdownItem(
                drinkOptionName = log.drinkOptionName,
                quantity = log.quantity,
                totalVolumeMl = log.volumeMl * log.quantity,
                alcoholGrams = alcoholGrams(log),
                calories = calories(log),
            )
        }

        val totalAlcoholGrams = breakdown.sumOf { it.alcoholGrams }
        val totalCalories = breakdown.sumOf { it.calories }
        val durationMinutes = Duration.between(session.startTime, session.endTime).toMinutes()

        return AnalysisSummary(
            session = session,
            totalAlcoholGrams = totalAlcoholGrams,
            totalCalories = totalCalories,
            standardDrinks = totalAlcoholGrams / STANDARD_DRINK_GRAMS,
            durationMinutes = durationMinutes,
            drinkBreakdown = breakdown,
        )
    }
}
