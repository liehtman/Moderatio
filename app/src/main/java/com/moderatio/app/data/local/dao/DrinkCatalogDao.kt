package com.moderatio.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.moderatio.app.data.local.entity.DrinkCategoryEntity
import com.moderatio.app.data.local.entity.DrinkOptionEntity
import com.moderatio.app.data.local.entity.DrinkSubcategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DrinkCatalogDao {

    @Query("SELECT * FROM drink_categories ORDER BY display_order")
    fun getAllCategories(): Flow<List<DrinkCategoryEntity>>

    @Query("SELECT * FROM drink_subcategories WHERE category_id = :categoryId ORDER BY display_order")
    fun getSubcategoriesByCategory(categoryId: Long): Flow<List<DrinkSubcategoryEntity>>

    @Query("SELECT * FROM drink_options WHERE subcategory_id = :subcategoryId ORDER BY display_order")
    fun getOptionsBySubcategory(subcategoryId: Long): Flow<List<DrinkOptionEntity>>

    @Query("SELECT * FROM drink_options WHERE id = :optionId")
    suspend fun getOptionById(optionId: Long): DrinkOptionEntity?

    @Query("SELECT * FROM drink_options WHERE name LIKE '%' || :query || '%' ORDER BY name")
    fun searchOptions(query: String): Flow<List<DrinkOptionEntity>>

    @Query(
        """
        SELECT sc.category_id FROM drink_options o
        INNER JOIN drink_subcategories sc ON o.subcategory_id = sc.id
        WHERE o.id = :optionId
        """,
    )
    suspend fun getCategoryIdForOption(optionId: Long): Long?

    @Query("SELECT COALESCE(MAX(id), 0) FROM drink_options")
    suspend fun getMaxOptionId(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOption(option: DrinkOptionEntity): Long

    /** Atomically reads MAX(id) and inserts with the next ID. */
    @Transaction
    suspend fun insertOptionWithNextId(option: DrinkOptionEntity): Long {
        val nextId = getMaxOptionId() + 1
        insertOption(option.copy(id = nextId))
        return nextId
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<DrinkCategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubcategories(subcategories: List<DrinkSubcategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(options: List<DrinkOptionEntity>)
}
