package com.bancodemo.app

import com.bancodemo.app.data.AppException
import com.bancodemo.app.domain.TransferFilter
import com.bancodemo.app.domain.TransferStatus
import com.bancodemo.app.ui.transfers.CreateTransferViewModel
import com.bancodemo.app.ui.transfers.ScheduledTransfersViewModel
import com.bancodemo.app.ui.transfers.TransferDetailViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class TransfersViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // --- Lista ---

    @Test
    fun list_initialLoad_showsFirstPage() {
        val viewModel = ScheduledTransfersViewModel(FakeScheduledTransfersRepository())

        val state = viewModel.uiState.value
        assertEquals(20, state.transfers.size)
        assertTrue(state.hasNextPage)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun list_loadNextPage_appendsWithoutDuplicates() {
        val viewModel = ScheduledTransfersViewModel(FakeScheduledTransfersRepository())

        viewModel.loadNextPage()

        val state = viewModel.uiState.value
        assertEquals(25, state.transfers.size)
        assertEquals(25, state.transfers.map { it.id }.distinct().size)
        assertFalse(state.hasNextPage)
    }

    @Test
    fun list_error_clearsLoadingAndAllowsRetry() {
        val repository = FakeScheduledTransfersRepository().apply { failure = AppException.Server(500) }
        val viewModel = ScheduledTransfersViewModel(repository)

        assertFalse(viewModel.uiState.value.isLoading)
        assertNotNull(viewModel.uiState.value.errorMessage)

        repository.failure = null
        viewModel.refresh()

        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals(20, viewModel.uiState.value.transfers.size)
    }

    @Test
    fun list_emptyResult_isNotAnError() {
        val viewModel = ScheduledTransfersViewModel(FakeScheduledTransfersRepository(mutableListOf()))

        val state = viewModel.uiState.value
        assertTrue(state.transfers.isEmpty())
        assertNull(state.errorMessage)
        assertFalse(state.isLoading)
    }

    @Test
    fun list_filter_reloadsFromFirstPage() {
        val repository = FakeScheduledTransfersRepository(
            mutableListOf(TransferFixtures.transfer(1), TransferFixtures.transfer(2, TransferStatus.CANCELED)),
        )
        val viewModel = ScheduledTransfersViewModel(repository)

        viewModel.onFilterSelected(TransferFilter.CANCELED)

        val state = viewModel.uiState.value
        assertEquals(TransferFilter.CANCELED, state.selectedFilter)
        assertEquals(listOf("trf-0002"), state.transfers.map { it.id })
        assertEquals(TransferFilter.CANCELED to 1, repository.listCalls.last())
    }

    // --- Detalle ---

    @Test
    fun detail_loadsTransfer() {
        val viewModel = TransferDetailViewModel("trf-0003", FakeScheduledTransfersRepository())

        assertEquals("trf-0003", viewModel.uiState.value.transfer?.id)
    }

    @Test
    fun detail_notFound_showsError() {
        val viewModel = TransferDetailViewModel("nope", FakeScheduledTransfersRepository())

        val state = viewModel.uiState.value
        assertNull(state.transfer)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun detail_cancel_updatesStatusAndFlagsChange() {
        val viewModel = TransferDetailViewModel("trf-0003", FakeScheduledTransfersRepository())

        viewModel.cancel()

        val state = viewModel.uiState.value
        assertEquals(TransferStatus.CANCELED, state.transfer?.status)
        assertTrue(state.changed)
        assertFalse(state.isCanceling)
        assertFalse(state.actionIsError)
    }

    @Test
    fun detail_cancelConflict_showsMessageAndSyncsState() {
        val repository = FakeScheduledTransfersRepository()
        val viewModel = TransferDetailViewModel("trf-0003", repository)
        // Otro cliente la canceló, y el servidor responde 409 a nuestro intento.
        repository.transfers[2] = repository.transfers[2].copy(status = TransferStatus.CANCELED)
        repository.cancelFailure = AppException.Conflict("TRANSFER_ALREADY_CANCELED", "La transferencia ya está cancelada.")

        viewModel.cancel()

        val state = viewModel.uiState.value
        assertTrue(state.actionIsError)
        assertEquals("La transferencia ya está cancelada.", state.actionMessage)
        assertEquals(TransferStatus.CANCELED, state.transfer?.status)
        assertFalse(state.isCanceling)
    }

    // --- Crear ---

    private val clock = Clock.fixed(Instant.parse("2026-11-20T12:00:00Z"), ZoneOffset.UTC)

    private fun CreateTransferViewModel.fillValid() {
        onAliasChange("Cuenta simulada")
        onAmountChange("15.25")
        onDateChange(LocalDate.of(2026, 11, 25))
        onTimeChange(LocalTime.of(10, 0))
    }

    @Test
    fun create_invalidForm_doesNotCallBackend() {
        val repository = FakeScheduledTransfersRepository()
        val viewModel = CreateTransferViewModel(repository, clock)

        viewModel.submit()

        val state = viewModel.uiState.value
        assertTrue(repository.createCalls.isEmpty())
        assertNotNull(state.errors.alias)
        assertNotNull(state.errors.amount)
        assertNotNull(state.errors.schedule)
    }

    @Test
    fun create_editingFieldClearsItsError() {
        val viewModel = CreateTransferViewModel(FakeScheduledTransfersRepository(), clock)
        viewModel.submit()

        viewModel.onAliasChange("Proveedor")

        assertNull(viewModel.uiState.value.errors.alias)
        assertNotNull(viewModel.uiState.value.errors.amount)
    }

    @Test
    fun create_validForm_createsOnce() {
        val repository = FakeScheduledTransfersRepository()
        val viewModel = CreateTransferViewModel(repository, clock)
        viewModel.fillValid()

        viewModel.submit()
        viewModel.submit() // un segundo envío no debe duplicar

        assertEquals(1, repository.createCalls.size)
        assertNotNull(viewModel.uiState.value.created)
        assertFalse(viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun create_serverValidationError_keepsFormAndShowsMessage() {
        val repository = FakeScheduledTransfersRepository().apply {
            failure = AppException.Validation("'amount' no puede superar 5000.00.")
        }
        val viewModel = CreateTransferViewModel(repository, clock)
        viewModel.fillValid()

        viewModel.submit()

        val state = viewModel.uiState.value
        assertEquals("'amount' no puede superar 5000.00.", state.submitError)
        assertEquals("Cuenta simulada", state.alias)
        assertNull(state.created)
        assertFalse(state.isSubmitting)
    }
}
