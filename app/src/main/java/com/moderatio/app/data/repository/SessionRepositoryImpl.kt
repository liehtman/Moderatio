package com.moderatio.app.data.repository

import com.moderatio.app.data.local.dao.SessionDao
import com.moderatio.app.data.local.mapper.toDomain
import com.moderatio.app.data.local.mapper.toEntity
import com.moderatio.app.domain.model.DrinkingSession
import com.moderatio.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepositoryImpl(
    private val dao: SessionDao,
) : SessionRepository {

    override suspend fun saveSession(session: DrinkingSession): Long {
        val entity = session.toEntity()
        val logEntities = session.logs.map { it.toEntity() }
        return dao.insertSessionWithLogs(entity, logEntities)
    }

    override suspend fun getSession(sessionId: Long): DrinkingSession? =
        dao.getSessionWithLogs(sessionId)?.toDomain()

    override fun getAllSessions(): Flow<List<DrinkingSession>> =
        dao.getAllSessionsWithLogs().map { list -> list.map { it.toDomain() } }

    override suspend fun deleteSession(sessionId: Long) {
        val sessionWithLogs = dao.getSessionWithLogs(sessionId) ?: return
        dao.deleteSession(sessionWithLogs.session)
    }
}
