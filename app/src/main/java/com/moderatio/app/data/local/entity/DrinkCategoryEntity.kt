package com.moderatio.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drink_categories")
data class DrinkCategoryEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    @ColumnInfo(name = "display_order")
    val displayOrder: Int,
    @ColumnInfo(name = "icon_name")
    val iconName: String? = null,
)
