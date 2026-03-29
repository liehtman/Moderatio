package com.moderatio.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.moderatio.app.data.local.entity.DrinkLogEntity
import com.moderatio.app.data.local.entity.DrinkingSessionEntity
import com.moderatio.app.data.local.entity.SessionWithLogs
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert
    suspend fun insertSession(session: DrinkingSessionEntity): Long

    @Insert
    suspend fun insertLogs(logs: List<DrinkLogEntity>)

    @Transaction
    suspend fun insertSessionWithLogs(
        session: DrinkingSessionEntity,
        logs: List<DrinkLogEntity>,
    ): Long {
        val sessionId = insertSession(session)
        val logsWithSessionId = logs.map { it.copy(sessionId = sessionId) }
        insertLogs(logsWithSessionId)
        return sessionId
    }

    @Transaction
    @Query("SELECT * FROM drinking_sessions WHERE id = :sessionId")
    suspend fun getSessionWithLogs(sessionId: Long): SessionWithLogs?

    @Transaction
    @Query("SELECT * FROM drinking_sessions ORDER BY start_time DESC")
    fun getAllSessionsWithLogs(): Flow<List<SessionWithLogs>>

    @Delete
    suspend fun deleteSession(session: DrinkingSessionEntity)
}
