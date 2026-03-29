package com.moderatio.app.domain.model

data class DrinkCategory(
    val id: Long,
    val name: String,
    val displayOrder: Int,
    val iconName: String? = null,
)
