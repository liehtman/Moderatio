package com.moderatio.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "drink_options",
    foreignKeys = [ForeignKey(
        entity = DrinkSubcategoryEntity::class,
        parentColumns = ["id"],
        childColumns = ["subcategory_id"],
        onDelete = ForeignKey.RESTRICT,
    )],
    indices = [Index("subcategory_id")],
)
data class DrinkOptionEntity(
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "subcategory_id")
    val subcategoryId: Long,
    val name: String,
    @ColumnInfo(name = "default_volume_ml")
    val defaultVolumeMl: Double,
    @ColumnInfo(name = "abv_percent")
    val abvPercent: Double,
    @ColumnInfo(name = "calories_per_serving")
    val caloriesPerServing: Double,
    @ColumnInfo(name = "display_order")
    val displayOrder: Int,
)
