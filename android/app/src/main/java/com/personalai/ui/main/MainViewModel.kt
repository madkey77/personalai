package com.personalai.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.personalai.data.local.model.SessionEntity
import com.personalai.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainUiState>(MainUiState.Loading)
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadSessions()
    }

    private fun loadSessions() {
        viewModelScope.launch {
            try {
                sessionRepository.getAllSessions()
                    .catch { e ->
                        _uiState.value = MainUiState.Error(e.message ?: "Unknown error")
                    }
                    .collect { sessions ->
                        _uiState.value = MainUiState.Success(sessions)
                    }
            } catch (e: Exception) {
                _uiState.value = MainUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun createNewSession() {
        viewModelScope.launch {
            try {
                val newSession = SessionEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "default_user", // In a real app, get from auth
                    name = "Session ${Date()}",
                    audioPath = "",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                sessionRepository.insertSession(newSession)
            } catch (e: Exception) {
                _uiState.value = MainUiState.Error(e.message ?: "Failed to create session")
            }
        }
    }
}

sealed class MainUiState {
    object Loading : MainUiState()
    data class Success(val sessions: List<SessionEntity>) : MainUiState()
    data class Error(val message: String) : MainUiState()
}