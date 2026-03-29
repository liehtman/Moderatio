package com.moderatio.app.domain.model

data class DrinkOption(
    val id: Long,
    val subcategoryId: Long,
    val name: String,
    val defaultVolumeMl: Double,
    val abvPercent: Double,
    val caloriesPerServing: Double,
    val displayOrder: Int,
)
