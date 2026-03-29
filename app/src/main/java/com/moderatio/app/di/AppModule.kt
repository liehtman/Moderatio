package com.moderatio.app.di

import android.content.Context
import com.moderatio.app.BuildConfig
import com.moderatio.app.data.local.ModeratioDatabase
import com.moderatio.app.data.remote.ChainedDrinkSearchApi
import com.moderatio.app.data.remote.DrinkSearchApi
import com.moderatio.app.data.remote.OpenFoodFactsApi
import com.moderatio.app.data.remote.UsdaFoodDataApi
import com.moderatio.app.data.repository.DrinkCatalogRepositoryImpl
import com.moderatio.app.data.repository.SessionRepositoryImpl
import com.moderatio.app.domain.DrinkCalculator
import com.moderatio.app.domain.repository.DrinkCatalogRepository
import com.moderatio.app.domain.repository.SessionRepository

/**
 * Simple manual DI container. All dependencies are lazy singletons.
 * Replace with Hilt when the dependency graph grows beyond comfort.
 */
object AppModule {

    private var context: Context? = null

    fun init(appContext: Context) {
        context = appContext.applicationContext
    }

    val database: ModeratioDatabase by lazy {
        ModeratioDatabase.create(context!!)
    }

    val drinkSearchApi: DrinkSearchApi by lazy {
        ChainedDrinkSearchApi(
            listOf(
                OpenFoodFactsApi(),
                UsdaFoodDataApi(BuildConfig.USDA_API_KEY),
            ),
        )
    }

    val drinkCatalogRepository: DrinkCatalogRepository by lazy {
        DrinkCatalogRepositoryImpl(database.drinkCatalogDao())
    }

    val sessionRepository: SessionRepository by lazy {
        SessionRepositoryImpl(database.sessionDao())
    }

    val drinkCalculator: DrinkCalculator by lazy {
        DrinkCalculator()
    }
}
