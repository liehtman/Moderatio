package com.moderatio.app.ui.session.builder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moderatio.app.di.AppModule
import com.moderatio.app.domain.DrinkCalculator
import com.moderatio.app.domain.model.DrinkLog
import com.moderatio.app.domain.model.DrinkingSession
import com.moderatio.app.domain.repository.DrinkCatalogRepository
import com.moderatio.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class SessionDrinkItem(
    val drinkOptionId: Long,
    val name: String,
    val defaultVolumeMl: Double,
    val volumeMl: Double,
    val abvPercent: Double,
    val originalCaloriesPerServing: Double,
    val caloriesPerServing: Double,
    val categoryId: Long,
    val quantity: Int = 1,
) {
    val totalCalories: Int get() = (caloriesPerServing * quantity).toInt()
    val totalAlcoholGrams: Double
        get() = volumeMl * (abvPercent / 100.0) * DrinkCalculator.ETHANOL_DENSITY * quantity
}

object VolumePresets {
    fun presetsForCategory(categoryId: Long): List<Double> = when (categoryId) {
        1L -> listOf(25.0, 30.0, 40.0, 50.0)
        2L -> listOf(500.0, 330.0, 355.0, 440.0, 568.0)
        3L -> listOf(125.0, 150.0, 175.0, 250.0)
        4L -> emptyList()
        else -> emptyList()
    }
}

data class SessionBuilderUiState(
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now(),
    val endTime: LocalTime = LocalTime.now(),
    val drinks: List<SessionDrinkItem> = emptyList(),
    val isSaving: Boolean = false,
    val savedSessionId: Long? = null,
    val hasUnsavedChanges: Boolean = false,
    val showDiscardDialog: Boolean = false,
) {
    val totalCalories: Int get() = drinks.sumOf { it.totalCalories }
    val totalAlcoholGrams: Double get() = drinks.sumOf { it.totalAlcoholGrams }
    val totalStandardDrinks: Double get() = totalAlcoholGrams / DrinkCalculator.STANDARD_DRINK_GRAMS
    val canSave: Boolean get() = drinks.isNotEmpty() && !isSaving
}

sealed interface SessionBuilderEvent {
    data class AddDrink(val drinkOptionId: Long) : SessionBuilderEvent
    data class IncrementQuantity(val drinkOptionId: Long) : SessionBuilderEvent
    data class DecrementQuantity(val drinkOptionId: Long) : SessionBuilderEvent
    data class RemoveDrink(val drinkOptionId: Long) : SessionBuilderEvent
    data class ChangeVolume(val drinkOptionId: Long, val newVolumeMl: Double) : SessionBuilderEvent
    data object Save : SessionBuilderEvent
    data object ShowDiscardDialog : SessionBuilderEvent
    data object DismissDiscardDialog : SessionBuilderEvent
    data object ConfirmDiscard : SessionBuilderEvent
}

class SessionBuilderViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val catalogRepository: DrinkCatalogRepository = AppModule.drinkCatalogRepository,
    private val sessionRepository: SessionRepository = AppModule.sessionRepository,
    private val calculator: DrinkCalculator = AppModule.drinkCalculator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionBuilderUiState())
    val uiState: StateFlow<SessionBuilderUiState> = _uiState.asStateFlow()

    init {
        // Read time range from NewSession via SavedStateHandle
        val date = savedStateHandle.get<String>("date")?.let { LocalDate.parse(it) }
            ?: LocalDate.now()
        val startTime = savedStateHandle.get<String>("start_time")?.let { LocalTime.parse(it) }
            ?: LocalTime.now()
        val endTime = savedStateHandle.get<String>("end_time")?.let { LocalTime.parse(it) }
            ?: LocalTime.now()

        _uiState.update {
            it.copy(date = date, startTime = startTime, endTime = endTime)
        }
    }

    fun onEvent(event: SessionBuilderEvent) {
        when (event) {
            is SessionBuilderEvent.AddDrink -> addDrink(event.drinkOptionId)
            is SessionBuilderEvent.IncrementQuantity -> updateQuantity(event.drinkOptionId, 1)
            is SessionBuilderEvent.DecrementQuantity -> updateQuantity(event.drinkOptionId, -1)
            is SessionBuilderEvent.RemoveDrink -> removeDrink(event.drinkOptionId)
            is SessionBuilderEvent.ChangeVolume -> changeVolume(event.drinkOptionId, event.newVolumeMl)
            SessionBuilderEvent.Save -> save()
            SessionBuilderEvent.ShowDiscardDialog -> _uiState.update { it.copy(showDiscardDialog = true) }
            SessionBuilderEvent.DismissDiscardDialog -> _uiState.update { it.copy(showDiscardDialog = false) }
            SessionBuilderEvent.ConfirmDiscard -> { /* handled by screen navigation */ }
        }
    }

    fun handleSelectedDrink(drinkOptionId: Long?) {
        if (drinkOptionId != null && drinkOptionId > 0) {
            addDrink(drinkOptionId)
        }
    }

    private fun addDrink(drinkOptionId: Long) {
        // Check if already in list — merge by incrementing quantity
        val existing = _uiState.value.drinks.find { it.drinkOptionId == drinkOptionId }
        if (existing != null) {
            updateQuantity(drinkOptionId, 1)
            return
        }

        viewModelScope.launch {
            val option = catalogRepository.getOption(drinkOptionId) ?: return@launch
            val categoryId = catalogRepository.getCategoryIdForOption(drinkOptionId) ?: 0L
            _uiState.update { state ->
                state.copy(
                    drinks = state.drinks + SessionDrinkItem(
                        drinkOptionId = option.id,
                        name = option.name,
                        defaultVolumeMl = option.defaultVolumeMl,
                        volumeMl = option.defaultVolumeMl,
                        abvPercent = option.abvPercent,
                        originalCaloriesPerServing = option.caloriesPerServing,
                        caloriesPerServing = option.caloriesPerServing,
                        categoryId = categoryId,
                    ),
                    hasUnsavedChanges = true,
                )
            }
        }
    }

    private fun updateQuantity(drinkOptionId: Long, delta: Int) {
        _uiState.update { state ->
            state.copy(
                drinks = state.drinks.map { drink ->
                    if (drink.drinkOptionId == drinkOptionId) {
                        drink.copy(quantity = (drink.quantity + delta).coerceAtLeast(1))
                    } else {
                        drink
                    }
                },
                hasUnsavedChanges = true,
            )
        }
    }

    private fun removeDrink(drinkOptionId: Long) {
        _uiState.update { state ->
            state.copy(
                drinks = state.drinks.filter { it.drinkOptionId != drinkOptionId },
                hasUnsavedChanges = true,
            )
        }
    }

    private fun changeVolume(drinkOptionId: Long, newVolumeMl: Double) {
        _uiState.update { state ->
            state.copy(
                drinks = state.drinks.map { drink ->
                    if (drink.drinkOptionId == drinkOptionId) {
                        val adjustedCalories =
                            drink.originalCaloriesPerServing * (newVolumeMl / drink.defaultVolumeMl)
                        drink.copy(
                            volumeMl = newVolumeMl,
                            caloriesPerServing = adjustedCalories,
                        )
                    } else {
                        drink
                    }
                },
                hasUnsavedChanges = true,
            )
        }
    }

    private fun save() {
        val state = _uiState.value
        if (!state.canSave) return

        _uiState.update { it.copy(isSaving = true) }

        val zone = ZoneId.systemDefault()
        val startInstant = state.date.atTime(state.startTime).atZone(zone).toInstant()
        var endInstant = state.date.atTime(state.endTime).atZone(zone).toInstant()
        // Handle midnight crossing
        if (endInstant.isBefore(startInstant)) {
            endInstant = state.date.plusDays(1).atTime(state.endTime).atZone(zone).toInstant()
        }

        val session = DrinkingSession(
            startTime = startInstant,
            endTime = endInstant,
            logs = state.drinks.map { drink ->
                DrinkLog(
                    sessionId = 0, // will be set by DAO
                    drinkOptionId = drink.drinkOptionId,
                    drinkOptionName = drink.name,
                    volumeMl = drink.volumeMl,
                    abvPercent = drink.abvPercent,
                    caloriesPerServing = drink.caloriesPerServing,
                    quantity = drink.quantity,
                    loggedAt = Instant.now(),
                )
            },
        )

        viewModelScope.launch {
            val sessionId = sessionRepository.saveSession(session)
            _uiState.update { it.copy(isSaving = false, savedSessionId = sessionId) }
        }
    }
}
