package com.moderatio.app.domain.repository

import com.moderatio.app.domain.model.DrinkCategory
import com.moderatio.app.domain.model.DrinkOption
import com.moderatio.app.domain.model.DrinkSubcategory
import kotlinx.coroutines.flow.Flow

interface DrinkCatalogRepository {
    fun getCategories(): Flow<List<DrinkCategory>>
    fun getSubcategories(categoryId: Long): Flow<List<DrinkSubcategory>>
    fun getOptions(subcategoryId: Long): Flow<List<DrinkOption>>
    suspend fun getOption(optionId: Long): DrinkOption?
    fun searchOptions(query: String): Flow<List<DrinkOption>>
    suspend fun getCategoryIdForOption(optionId: Long): Long?
    suspend fun saveCustomDrink(
        name: String,
        volumeMl: Double,
        abvPercent: Double,
        caloriesPerServing: Double,
    ): Long
}
