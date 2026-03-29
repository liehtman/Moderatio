package com.moderatio.app.domain.model

import java.time.Instant

data class DrinkingSession(
    val id: Long = 0,
    val startTime: Instant,
    val endTime: Instant,
    val note: String? = null,
    val createdAt: Instant = Instant.now(),
    val logs: List<DrinkLog> = emptyList(),
)
