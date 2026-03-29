package com.moderatio.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class SessionWithLogs(
    @Embedded
    val session: DrinkingSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "session_id",
    )
    val logs: List<DrinkLogEntity>,
)

data class CategoryWithSubcategories(
    @Embedded
    val category: DrinkCategoryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "category_id",
    )
    val subcategories: List<DrinkSubcategoryEntity>,
)

data class SubcategoryWithOptions(
    @Embedded
    val subcategory: DrinkSubcategoryEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subcategory_id",
    )
    val options: List<DrinkOptionEntity>,
)
