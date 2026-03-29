package com.moderatio.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moderatio.app.di.AppModule
import com.moderatio.app.domain.DrinkCalculator
import com.moderatio.app.domain.model.DrinkingSession
import com.moderatio.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class HomeUiState(
    val sessions: List<SessionSummary> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

data class SessionSummary(
    val id: Long,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val drinkCount: Int,
    val totalCalories: Int,
    val totalStandardDrinks: Double,
)

class HomeViewModel(
    private val sessionRepository: SessionRepository = AppModule.sessionRepository,
    private val calculator: DrinkCalculator = AppModule.drinkCalculator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadSessions()
    }

    private fun loadSessions() {
        viewModelScope.launch {
            sessionRepository.getAllSessions()
                .catch { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load sessions",
                    )
                }
                .collect { sessions ->
                    _uiState.value = HomeUiState(
                        sessions = sessions.map { it.toSummary() },
                        isLoading = false,
                    )
                }
        }
    }

    private fun DrinkingSession.toSummary(): SessionSummary {
        val zone = ZoneId.systemDefault()
        val analysis = calculator.analyze(this)
        return SessionSummary(
            id = id,
            date = startTime.atZone(zone).toLocalDate(),
            startTime = this.startTime.atZone(zone).toLocalTime(),
            endTime = this.endTime.atZone(zone).toLocalTime(),
            drinkCount = logs.sumOf { it.quantity },
            totalCalories = analysis.totalCalories.toInt(),
            totalStandardDrinks = analysis.standardDrinks,
        )
    }
}
