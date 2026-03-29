package com.moderatio.app.data.repository

import com.moderatio.app.data.local.dao.DrinkCatalogDao
import com.moderatio.app.data.local.entity.DrinkOptionEntity
import com.moderatio.app.data.local.mapper.toDomain
import com.moderatio.app.domain.model.DrinkCategory
import com.moderatio.app.domain.model.DrinkOption
import com.moderatio.app.domain.model.DrinkSubcategory
import com.moderatio.app.domain.repository.DrinkCatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DrinkCatalogRepositoryImpl(
    private val dao: DrinkCatalogDao,
) : DrinkCatalogRepository {

    override fun getCategories(): Flow<List<DrinkCategory>> =
        dao.getAllCategories().map { entities -> entities.map { it.toDomain() } }

    override fun getSubcategories(categoryId: Long): Flow<List<DrinkSubcategory>> =
        dao.getSubcategoriesByCategory(categoryId).map { entities -> entities.map { it.toDomain() } }

    override fun getOptions(subcategoryId: Long): Flow<List<DrinkOption>> =
        dao.getOptionsBySubcategory(subcategoryId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getOption(optionId: Long): DrinkOption? =
        dao.getOptionById(optionId)?.toDomain()

    override fun searchOptions(query: String): Flow<List<DrinkOption>> =
        dao.searchOptions(query).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getCategoryIdForOption(optionId: Long): Long? =
        dao.getCategoryIdForOption(optionId)

    override suspend fun saveCustomDrink(
        name: String,
        volumeMl: Double,
        abvPercent: Double,
        caloriesPerServing: Double,
    ): Long {
        val subcategoryId = classifyByAbv(abvPercent)
        val entity = DrinkOptionEntity(
            id = 0, // placeholder — insertOptionWithNextId assigns the real ID
            subcategoryId = subcategoryId,
            name = name,
            defaultVolumeMl = volumeMl,
            abvPercent = abvPercent,
            caloriesPerServing = caloriesPerServing,
            displayOrder = 0,
        )
        return dao.insertOptionWithNextId(entity)
    }

    /** Auto-classify into "Other" subcategory of the right category based on ABV. */
    private fun classifyByAbv(abvPercent: Double): Long = when {
        abvPercent >= 20.0 -> 19L  // Shot > Other
        abvPercent >= 8.0 -> 22L   // Cocktail > Other (liqueurs, cocktails, fortified wines)
        else -> 20L                 // Beer > Other
    }
}
