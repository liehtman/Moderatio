package com.moderatio.app.ui.session.newsession

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

data class NewSessionUiState(
    val date: LocalDate = LocalDate.now(),
    val startTime: LocalTime = LocalTime.now().truncatedTo(ChronoUnit.HOURS),
    val endTime: LocalTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES),
    val showDatePicker: Boolean = false,
    val showStartTimePicker: Boolean = false,
    val showEndTimePicker: Boolean = false,
    val validationError: String? = null,
) {
    val isValid: Boolean
        get() = startTime != endTime
}

sealed interface NewSessionEvent {
    data class SetDate(val date: LocalDate) : NewSessionEvent
    data class SetStartTime(val time: LocalTime) : NewSessionEvent
    data class SetEndTime(val time: LocalTime) : NewSessionEvent
    data object ToggleDatePicker : NewSessionEvent
    data object ToggleStartTimePicker : NewSessionEvent
    data object ToggleEndTimePicker : NewSessionEvent
}

class NewSessionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NewSessionUiState())
    val uiState: StateFlow<NewSessionUiState> = _uiState.asStateFlow()

    fun onEvent(event: NewSessionEvent) {
        when (event) {
            is NewSessionEvent.SetDate -> _uiState.update {
                it.copy(date = event.date, showDatePicker = false)
            }
            is NewSessionEvent.SetStartTime -> _uiState.update {
                it.copy(startTime = event.time, showStartTimePicker = false, validationError = null)
            }
            is NewSessionEvent.SetEndTime -> _uiState.update {
                it.copy(endTime = event.time, showEndTimePicker = false, validationError = null)
            }
            NewSessionEvent.ToggleDatePicker -> _uiState.update {
                it.copy(showDatePicker = !it.showDatePicker)
            }
            NewSessionEvent.ToggleStartTimePicker -> _uiState.update {
                it.copy(showStartTimePicker = !it.showStartTimePicker)
            }
            NewSessionEvent.ToggleEndTimePicker -> _uiState.update {
                it.copy(showEndTimePicker = !it.showEndTimePicker)
            }
        }
    }
}
