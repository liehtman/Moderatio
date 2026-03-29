package com.moderatio.app.domain.model

data class DrinkSubcategory(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val displayOrder: Int,
)
