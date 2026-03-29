package com.moderatio.app.data.local.mapper

import com.moderatio.app.data.local.entity.DrinkLogEntity
import com.moderatio.app.data.local.entity.DrinkingSessionEntity
import com.moderatio.app.data.local.entity.SessionWithLogs
import com.moderatio.app.domain.model.DrinkLog
import com.moderatio.app.domain.model.DrinkingSession
import java.time.Instant

fun DrinkLogEntity.toDomain() = DrinkLog(
    id = id,
    sessionId = sessionId,
    drinkOptionId = drinkOptionId,
    drinkOptionName = drinkOptionName,
    volumeMl = volumeMl,
    abvPercent = abvPercent,
    caloriesPerServing = caloriesPerServing,
    quantity = quantity,
    loggedAt = Instant.ofEpochMilli(loggedAt),
)

fun DrinkingSessionEntity.toDomain(logs: List<DrinkLog> = emptyList()) = DrinkingSession(
    id = id,
    startTime = Instant.ofEpochMilli(startTime),
    endTime = Instant.ofEpochMilli(endTime),
    note = note,
    createdAt = Instant.ofEpochMilli(createdAt),
    logs = logs,
)

fun SessionWithLogs.toDomain() = session.toDomain(
    logs = logs.map { it.toDomain() },
)

fun DrinkingSession.toEntity() = DrinkingSessionEntity(
    id = id,
    startTime = startTime.toEpochMilli(),
    endTime = endTime.toEpochMilli(),
    note = note,
    createdAt = createdAt.toEpochMilli(),
)

fun DrinkLog.toEntity() = DrinkLogEntity(
    id = id,
    sessionId = sessionId,
    drinkOptionId = drinkOptionId,
    drinkOptionName = drinkOptionName,
    volumeMl = volumeMl,
    abvPercent = abvPercent,
    caloriesPerServing = caloriesPerServing,
    quantity = quantity,
    loggedAt = loggedAt.toEpochMilli(),
)
