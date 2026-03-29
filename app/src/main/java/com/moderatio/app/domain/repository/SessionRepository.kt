package com.moderatio.app.domain.repository

import com.moderatio.app.domain.model.DrinkingSession
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    suspend fun saveSession(session: DrinkingSession): Long
    suspend fun getSession(sessionId: Long): DrinkingSession?
    fun getAllSessions(): Flow<List<DrinkingSession>>
    suspend fun deleteSession(sessionId: Long)
}
