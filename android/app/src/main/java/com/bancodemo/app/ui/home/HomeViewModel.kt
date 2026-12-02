package com.bancodemo.app.ui.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.HomeRepository
import com.bancodemo.app.data.userMessage
import com.bancodemo.app.domain.HomeOverview
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val overview: HomeOverview? = null,
    val errorMessage: String? = null,
)

class HomeViewModel(private val repository: HomeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = HomeUiState(isLoading = true)
        viewModelScope.launch {
            val startedAt = System.nanoTime()
            try {
                coroutineScope {
                    val overview = async { timed("overview", startedAt) { repository.overview() } }
                    val sections = listOf(
                        async { timed("offers", startedAt) { repository.offers() } },
                        async { timed("notifications", startedAt) { repository.notifications() } },
                        async { timed("insights", startedAt) { repository.insights() } },
                        async { timed("preferences", startedAt) { repository.preferences() } },
                    )
                    (sections + overview).awaitAll()
                    _uiState.value = HomeUiState(isLoading = false, overview = overview.await())
                }
                Log.d(TAG, "Inicio listo en ${elapsedMs(startedAt)} ms")
            } catch (e: AppException) {
                _uiState.value = HomeUiState(isLoading = false, errorMessage = e.userMessage())
            }
        }
    }

    private suspend fun <T> timed(name: String, startedAt: Long, block: suspend () -> T): T =
        block().also { Log.d(TAG, "$name disponible a los ${elapsedMs(startedAt)} ms") }

    private fun elapsedMs(startedAt: Long) = (System.nanoTime() - startedAt) / 1_000_000

    companion object {
        const val TAG = "BancoDemoHome"

        fun factory(repository: HomeRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { HomeViewModel(repository) }
        }
    }
}
