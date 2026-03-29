package com.moderatio.app.data.remote

/**
 * Common interface for drink search APIs.
 * Implementations query external services for alcoholic beverage data.
 */
interface DrinkSearchApi {
    suspend fun search(query: String): List<WebDrinkResult>
}

data class WebDrinkResult(
    val name: String,
    val abvPercent: Double,
    val caloriesPer100ml: Double,
) {
    val defaultVolumeMl: Double
        get() = when {
            abvPercent >= 20.0 -> 40.0   // spirit → shot
            abvPercent >= 8.0 -> 150.0    // wine → glass
            else -> 500.0                  // beer → pint
        }

    val caloriesPerServing: Double
        get() = caloriesPer100ml * (defaultVolumeMl / 100.0)
}
