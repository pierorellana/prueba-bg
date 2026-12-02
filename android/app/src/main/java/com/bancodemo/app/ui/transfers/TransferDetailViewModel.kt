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
import com.bancodemo.app.domain.TransferStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransferDetailUiState(
    val isLoading: Boolean = true,
    val transfer: ScheduledTransfer? = null,
    /** Error al cargar el detalle. */
    val errorMessage: String? = null,
    val isCanceling: Boolean = false,
    /** Resultado de la última acción de cancelar (éxito o error). */
    val actionMessage: String? = null,
    val actionIsError: Boolean = false,
    /** El estado cambió desde esta pantalla: la lista debe recargarse al volver. */
    val changed: Boolean = false,
)

class TransferDetailViewModel(
    private val transferId: String,
    private val repository: ScheduledTransfersRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferDetailUiState())
    val uiState: StateFlow<TransferDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val transfer = repository.get(transferId)
                _uiState.update { it.copy(isLoading = false, transfer = transfer) }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.userMessage()) }
            }
        }
    }

    fun cancel() {
        val current = _uiState.value
        val transfer = current.transfer ?: return
        if (current.isCanceling || transfer.status != TransferStatus.PENDING) return

        _uiState.update { it.copy(isCanceling = true, actionMessage = null) }
        viewModelScope.launch {
            try {
                val canceled = repository.cancel(transfer.id)
                _uiState.update {
                    it.copy(
                        transfer = canceled,
                        isCanceling = false,
                        changed = true,
                        actionMessage = "Transferencia cancelada correctamente.",
                        actionIsError = false,
                    )
                }
            } catch (e: AppException.Conflict) {
                // Ya estaba cancelada en el servidor: se informa y se sincroniza el estado real.
                _uiState.update {
                    it.copy(isCanceling = false, actionMessage = e.userMessage(), actionIsError = true)
                }
                syncAfterConflict()
            } catch (e: AppException) {
                _uiState.update {
                    it.copy(isCanceling = false, actionMessage = e.userMessage(), actionIsError = true)
                }
            }
        }
    }

    private suspend fun syncAfterConflict() {
        try {
            val fresh = repository.get(transferId)
            _uiState.update { it.copy(transfer = fresh, changed = true) }
        } catch (e: AppException) {
            // Se conserva el mensaje del conflicto; el usuario puede reintentar abriendo de nuevo el detalle.
        }
    }

    companion object {
        fun factory(transferId: String, repository: ScheduledTransfersRepository): ViewModelProvider.Factory =
            viewModelFactory { initializer { TransferDetailViewModel(transferId, repository) } }
    }
}
