package com.bancodemo.app.ui.movements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.MovementsRepository
import com.bancodemo.app.data.userMessage
import com.bancodemo.app.domain.Movement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface MovementDetailUiState {
    data object Loading : MovementDetailUiState
    data class Content(val movement: Movement) : MovementDetailUiState
    data class Error(val message: String) : MovementDetailUiState
}

class MovementDetailViewModel(
    private val movementId: String,
    private val repository: MovementsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MovementDetailUiState>(MovementDetailUiState.Loading)
    val uiState: StateFlow<MovementDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = MovementDetailUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                MovementDetailUiState.Content(repository.getMovement(movementId))
            } catch (e: AppException) {
                MovementDetailUiState.Error(e.userMessage())
            }
        }
    }

    companion object {
        fun factory(movementId: String, repository: MovementsRepository): ViewModelProvider.Factory =
            viewModelFactory { initializer { MovementDetailViewModel(movementId, repository) } }
    }
}
