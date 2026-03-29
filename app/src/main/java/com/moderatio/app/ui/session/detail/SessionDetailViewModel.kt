package com.moderatio.app.ui.session.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moderatio.app.di.AppModule
import com.moderatio.app.domain.DrinkCalculator
import com.moderatio.app.domain.model.AnalysisSummary
import com.moderatio.app.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionDetailUiState(
    val summary: AnalysisSummary? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val showDeleteConfirmation: Boolean = false,
    val isDeleted: Boolean = false,
)

sealed interface SessionDetailEvent {
    data object RequestDelete : SessionDetailEvent
    data object ConfirmDelete : SessionDetailEvent
    data object DismissDelete : SessionDetailEvent
}

class SessionDetailViewModel(
    private val sessionId: Long,
    private val sessionRepository: SessionRepository = AppModule.sessionRepository,
    private val calculator: DrinkCalculator = AppModule.drinkCalculator,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState.asStateFlow()

    init {
        loadSession()
    }

    fun onEvent(event: SessionDetailEvent) {
        when (event) {
            SessionDetailEvent.RequestDelete -> _uiState.update {
                it.copy(showDeleteConfirmation = true)
            }
            SessionDetailEvent.DismissDelete -> _uiState.update {
                it.copy(showDeleteConfirmation = false)
            }
            SessionDetailEvent.ConfirmDelete -> deleteSession()
        }
    }

    private fun loadSession() {
        viewModelScope.launch {
            val session = sessionRepository.getSession(sessionId)
            if (session != null) {
                _uiState.update {
                    it.copy(summary = calculator.analyze(session), isLoading = false)
                }
            } else {
                _uiState.update {
                    it.copy(error = "Session not found", isLoading = false)
                }
            }
        }
    }

    private fun deleteSession() {
        viewModelScope.launch {
            sessionRepository.deleteSession(sessionId)
            _uiState.update { it.copy(showDeleteConfirmation = false, isDeleted = true) }
        }
    }
}
