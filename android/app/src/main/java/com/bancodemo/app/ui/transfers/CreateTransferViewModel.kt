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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime

data class CreateTransferUiState(
    val alias: String = "",
    val amount: String = "",
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val note: String = "",
    val errors: TransferFormErrors = TransferFormErrors(),
    val isSubmitting: Boolean = false,
    /** Error devuelto por el servidor o de red; el formulario se conserva para reintentar. */
    val submitError: String? = null,
    val created: ScheduledTransfer? = null,
)

class CreateTransferViewModel(
    private val repository: ScheduledTransfersRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateTransferUiState())
    val uiState: StateFlow<CreateTransferUiState> = _uiState.asStateFlow()

    fun onAliasChange(value: String) =
        _uiState.update { it.copy(alias = value, errors = it.errors.copy(alias = null), submitError = null) }

    fun onAmountChange(value: String) =
        _uiState.update { it.copy(amount = value, errors = it.errors.copy(amount = null), submitError = null) }

    fun onDateChange(value: LocalDate) =
        _uiState.update { it.copy(date = value, errors = it.errors.copy(schedule = null), submitError = null) }

    fun onTimeChange(value: LocalTime) =
        _uiState.update { it.copy(time = value, errors = it.errors.copy(schedule = null), submitError = null) }

    fun onNoteChange(value: String) =
        _uiState.update { it.copy(note = value, errors = it.errors.copy(note = null), submitError = null) }

    fun submit() {
        val state = _uiState.value
        // Evita envíos duplicados: el backend no es idempotente y crearía dos transferencias.
        if (state.isSubmitting || state.created != null) return

        val input = TransferFormInput(state.alias, state.amount, state.date, state.time, state.note)
        when (val result = TransferFormValidator.validate(input, clock.instant(), clock.zone)) {
            is FormValidation.Invalid -> _uiState.update { it.copy(errors = result.errors, submitError = null) }
            is FormValidation.Valid -> {
                _uiState.update { it.copy(isSubmitting = true, errors = TransferFormErrors(), submitError = null) }
                viewModelScope.launch {
                    try {
                        val created = repository.create(result.transfer)
                        _uiState.update { it.copy(isSubmitting = false, created = created) }
                    } catch (e: AppException) {
                        _uiState.update { it.copy(isSubmitting = false, submitError = e.userMessage()) }
                    }
                }
            }
        }
    }

    companion object {
        fun factory(repository: ScheduledTransfersRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { CreateTransferViewModel(repository) }
        }
    }
}
