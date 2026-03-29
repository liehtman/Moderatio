package com.moderatio.app.domain.model

data class AnalysisSummary(
    val session: DrinkingSession,
    val totalAlcoholGrams: Double,
    val totalCalories: Double,
    val standardDrinks: Double,
    val durationMinutes: Long,
    val drinkBreakdown: List<DrinkBreakdownItem>,
)

data class DrinkBreakdownItem(
    val drinkOptionName: String,
    val quantity: Int,
    val totalVolumeMl: Double,
    val alcoholGrams: Double,
    val calories: Double,
)
