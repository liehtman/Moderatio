package com.moderatio.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "drink_logs",
    foreignKeys = [
        ForeignKey(
            entity = DrinkingSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = DrinkOptionEntity::class,
            parentColumns = ["id"],
            childColumns = ["drink_option_id"],
            onDelete = ForeignKey.RESTRICT,
        ),
    ],
    indices = [Index("session_id"), Index("drink_option_id")],
)
data class DrinkLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "session_id")
    val sessionId: Long,
    @ColumnInfo(name = "drink_option_id")
    val drinkOptionId: Long,
    @ColumnInfo(name = "drink_option_name")
    val drinkOptionName: String,
    @ColumnInfo(name = "volume_ml")
    val volumeMl: Double,
    @ColumnInfo(name = "abv_percent")
    val abvPercent: Double,
    @ColumnInfo(name = "calories_per_serving")
    val caloriesPerServing: Double,
    val quantity: Int = 1,
    @ColumnInfo(name = "logged_at")
    val loggedAt: Long = System.currentTimeMillis(),
)
