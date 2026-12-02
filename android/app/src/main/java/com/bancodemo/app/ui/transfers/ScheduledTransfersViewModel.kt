package com.bancodemo.app.ui.transfers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.ScheduledTransfersRepository
import com.bancodemo.app.data.userMessage
import com.bancodemo.app.domain.ScheduledTransfer
import com.bancodemo.app.domain.TransferFilter
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScheduledTransfersUiState(
    val selectedFilter: TransferFilter = TransferFilter.ALL,
    val transfers: List<ScheduledTransfer> = emptyList(),
    val currentPage: Int = 0,
    val hasNextPage: Boolean = false,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val loadMoreError: String? = null,
)

class ScheduledTransfersViewModel(private val repository: ScheduledTransfersRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduledTransfersUiState())
    val uiState: StateFlow<ScheduledTransfersUiState> = _uiState.asStateFlow()

    // Una sola carga activa: al cambiar de filtro se cancela la anterior para que una respuesta
    // tardía no pise a la vigente.
    private var loadJob: Job? = null

    init {
        loadFirstPage()
    }

    fun onFilterSelected(filter: TransferFilter) {
        if (filter == _uiState.value.selectedFilter) return
        _uiState.update { it.copy(selectedFilter = filter) }
        loadFirstPage()
    }

    /** Reintento y recarga tras crear o cancelar una transferencia. */
    fun refresh() = loadFirstPage()

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasNextPage) return

        _uiState.update { it.copy(isLoadingMore = true, loadMoreError = null) }
        loadJob = viewModelScope.launch {
            try {
                val next = repository.list(state.selectedFilter, page = state.currentPage + 1)
                _uiState.update {
                    it.copy(
                        // distinctBy: si se creó/canceló algo entre páginas, evita ids repetidos (claves de LazyColumn).
                        transfers = (it.transfers + next.items).distinctBy { t -> t.id },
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

    private fun loadFirstPage() {
        loadJob?.cancel()
        _uiState.update {
            it.copy(isLoading = true, isLoadingMore = false, errorMessage = null, loadMoreError = null)
        }
        val filter = _uiState.value.selectedFilter
        loadJob = viewModelScope.launch {
            try {
                val page = repository.list(filter, page = 1)
                _uiState.update {
                    it.copy(
                        transfers = page.items,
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
        fun factory(repository: ScheduledTransfersRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { ScheduledTransfersViewModel(repository) }
        }
    }
}
