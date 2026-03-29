package com.moderatio.app.domain.model

import java.time.Instant

data class DrinkLog(
    val id: Long = 0,
    val sessionId: Long,
    val drinkOptionId: Long,
    val drinkOptionName: String,
    val volumeMl: Double,
    val abvPercent: Double,
    val caloriesPerServing: Double,
    val quantity: Int = 1,
    val loggedAt: Instant = Instant.now(),
)
