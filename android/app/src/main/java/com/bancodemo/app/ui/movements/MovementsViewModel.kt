package com.bancodemo.app.ui.movements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.MovementsRepository
import com.bancodemo.app.data.userMessage
import com.bancodemo.app.domain.AccountSummary
import com.bancodemo.app.domain.Movement
import com.bancodemo.app.domain.MovementFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MovementsUiState(
    val selectedFilter: MovementFilter = MovementFilter.ALL,
    val summary: AccountSummary? = null,
    val isSummaryLoading: Boolean = false,
    val summaryError: String? = null,
    val movements: List<Movement> = emptyList(),
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val loadMoreError: String? = null,
)

class MovementsViewModel(private val repository: MovementsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MovementsUiState())
    val uiState: StateFlow<MovementsUiState> = _uiState.asStateFlow()

    init {
        refreshSummary()
        loadFirstPage(MovementFilter.ALL)
    }

    fun refreshSummary() {
        _uiState.update { it.copy(isSummaryLoading = true, summaryError = null) }
        viewModelScope.launch {
            try {
                val summary = repository.getAccountSummary()
                _uiState.update { it.copy(summary = summary, isSummaryLoading = false) }
            } catch (e: AppException) {
                _uiState.update { it.copy(isSummaryLoading = false, summaryError = e.userMessage()) }
            }
        }
    }

    fun onFilterSelected(filter: MovementFilter) {
        if (filter == _uiState.value.selectedFilter) return
        _uiState.update { it.copy(selectedFilter = filter) }
        loadFirstPage(filter)
    }

    fun retry() {
        loadFirstPage(_uiState.value.selectedFilter)
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return

        _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }
        viewModelScope.launch {
            try {
                val next = repository.getMovements(state.selectedFilter, page = state.currentPage + 1)
                _uiState.update {
                    it.copy(
                        movements = it.movements + next.items,
                        currentPage = next.page,
                        hasNextPage = next.hasNextPage,
                        isLoadingMore = false,
                    )
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoadingMore = false, loadMoreError = e.userMessage()) }
            }
        }
    }

    private fun loadFirstPage(filter: MovementFilter) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, loadMoreError = null) }
        viewModelScope.launch {
            try {
                val page = repository.getMovements(filter, page = 1)
                _uiState.update {
                    it.copy(
                        movements = page.items,
                        currentPage = page.page,
                        hasNextPage = page.hasNextPage,
                        isLoading = false,
                    )
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.userMessage()) }
            }
        }
    }

    companion object {
        fun factory(repository: MovementsRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { MovementsViewModel(repository) }
        }
    }
}
