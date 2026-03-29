package com.moderatio.app.ui.analysis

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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class AnalysisPeriod(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
    ALL_TIME("All Time"),
}

data class CategoryStats(
    val categoryName: String,
    val totalCalories: Int,
    val totalStandardDrinks: Double,
    val drinkCount: Int,
)

data class AnalysisSessionItem(
    val id: Long,
    val date: LocalDate,
    val startTime: LocalTime,
    val totalCalories: Int,
    val totalStandardDrinks: Double,
)

data class AnalysisUiState(
    val selectedPeriod: AnalysisPeriod = AnalysisPeriod.WEEK,
    val totalCalories: Int = 0,
    val totalStandardDrinks: Double = 0.0,
    val totalAlcoholGrams: Double = 0.0,
    val sessionCount: Int = 0,
    val categoryBreakdown: List<CategoryStats> = emptyList(),
    val sessions: List<AnalysisSessionItem> = emptyList(),
    val isLoading: Boolean = true,
)

class AnalysisViewModel(
    private val sessionRepository: SessionRepository = AppModule.sessionRepository,
    private val calculator: DrinkCalculator = AppModule.drinkCalculator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalysisUiState())
    val uiState: StateFlow<AnalysisUiState> = _uiState.asStateFlow()

    private var allSessions: List<DrinkingSession> = emptyList()

    init {
        loadSessions()
    }

    fun setPeriod(period: AnalysisPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        computeAnalysis()
    }

    private fun loadSessions() {
        viewModelScope.launch {
            sessionRepository.getAllSessions()
                .catch { e -> android.util.Log.e("AnalysisVM", "Failed to load sessions", e) }
                .collect { sessions ->
                    allSessions = sessions
                    computeAnalysis()
                }
        }
    }

    private fun computeAnalysis() {
        val period = _uiState.value.selectedPeriod
        val zone = ZoneId.systemDefault()
        val now = Instant.now()
        val cutoff = when (period) {
            AnalysisPeriod.WEEK -> now.minus(7, ChronoUnit.DAYS)
            AnalysisPeriod.MONTH -> now.minus(30, ChronoUnit.DAYS)
            AnalysisPeriod.ALL_TIME -> Instant.EPOCH
        }

        val filtered = allSessions.filter { it.startTime.isAfter(cutoff) }
        val analyses = filtered.map { calculator.analyze(it) }

        val totalCalories = analyses.sumOf { it.totalCalories }
        val totalAlcoholGrams = analyses.sumOf { it.totalAlcoholGrams }

        // Category breakdown: group all drink logs by their option name prefix
        // For MVP, group by drink option name since we don't have category info on logs
        val allBreakdownItems = analyses.flatMap { it.drinkBreakdown }
        val grouped = allBreakdownItems.groupBy { it.drinkOptionName }
        val categoryBreakdown = grouped.map { (name, items) ->
            CategoryStats(
                categoryName = name,
                totalCalories = items.sumOf { it.calories }.toInt(),
                totalStandardDrinks = items.sumOf { it.alcoholGrams } / DrinkCalculator.STANDARD_DRINK_GRAMS,
                drinkCount = items.sumOf { it.quantity },
            )
        }.sortedByDescending { it.totalCalories }

        val sessionItems = analyses.map { analysis ->
            AnalysisSessionItem(
                id = analysis.session.id,
                date = analysis.session.startTime.atZone(zone).toLocalDate(),
                startTime = analysis.session.startTime.atZone(zone).toLocalTime(),
                totalCalories = analysis.totalCalories.toInt(),
                totalStandardDrinks = analysis.standardDrinks,
            )
        }

        _uiState.update {
            it.copy(
                totalCalories = totalCalories.toInt(),
                totalStandardDrinks = totalAlcoholGrams / DrinkCalculator.STANDARD_DRINK_GRAMS,
                totalAlcoholGrams = totalAlcoholGrams,
                sessionCount = filtered.size,
                categoryBreakdown = categoryBreakdown,
                sessions = sessionItems,
                isLoading = false,
            )
        }
    }
}
