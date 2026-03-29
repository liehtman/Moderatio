package com.moderatio.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "drink_subcategories",
    foreignKeys = [ForeignKey(
        entity = DrinkCategoryEntity::class,
        parentColumns = ["id"],
        childColumns = ["category_id"],
        onDelete = ForeignKey.RESTRICT,
    )],
    indices = [Index("category_id")],
)
data class DrinkSubcategoryEntity(
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "category_id")
    val categoryId: Long,
    val name: String,
    @ColumnInfo(name = "display_order")
    val displayOrder: Int,
)
