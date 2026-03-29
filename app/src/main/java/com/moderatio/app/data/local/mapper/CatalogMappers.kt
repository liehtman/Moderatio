package com.moderatio.app.data.local.mapper

import com.moderatio.app.data.local.entity.DrinkCategoryEntity
import com.moderatio.app.data.local.entity.DrinkOptionEntity
import com.moderatio.app.data.local.entity.DrinkSubcategoryEntity
import com.moderatio.app.domain.model.DrinkCategory
import com.moderatio.app.domain.model.DrinkOption
import com.moderatio.app.domain.model.DrinkSubcategory

fun DrinkCategoryEntity.toDomain() = DrinkCategory(
    id = id,
    name = name,
    displayOrder = displayOrder,
    iconName = iconName,
)

fun DrinkSubcategoryEntity.toDomain() = DrinkSubcategory(
    id = id,
    categoryId = categoryId,
    name = name,
    displayOrder = displayOrder,
)

fun DrinkOptionEntity.toDomain() = DrinkOption(
    id = id,
    subcategoryId = subcategoryId,
    name = name,
    defaultVolumeMl = defaultVolumeMl,
    abvPercent = abvPercent,
    caloriesPerServing = caloriesPerServing,
    displayOrder = displayOrder,
)
