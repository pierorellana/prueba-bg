package com.bancodemo.app

import com.bancodemo.app.data.AppException
import com.bancodemo.app.domain.MovementFilter
import com.bancodemo.app.domain.MovementKind
import com.bancodemo.app.ui.movements.MovementDetailUiState
import com.bancodemo.app.ui.movements.MovementDetailViewModel
import com.bancodemo.app.ui.movements.MovementsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MovementsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialLoad_showsSummaryAndFirstPage() {
        val viewModel = MovementsViewModel(FakeMovementsRepository())

        val state = viewModel.uiState.value
        assertEquals(Fixtures.summary, state.summary)
        assertEquals(20, state.movements.size)
        assertEquals(MovementFilter.ALL, state.selectedFilter)
        assertTrue(state.hasNextPage)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun selectingFilter_showsOnlyThatKind() {
        val viewModel = MovementsViewModel(FakeMovementsRepository())

        viewModel.onFilterSelected(MovementFilter.CREDIT)

        val state = viewModel.uiState.value
        assertEquals(MovementFilter.CREDIT, state.selectedFilter)
        assertEquals(15, state.movements.size)
        assertTrue(state.movements.all { it.kind == MovementKind.CREDIT })
        assertFalse(state.hasNextPage)
    }

    @Test
    fun loadNextPage_appendsItems() {
        val viewModel = MovementsViewModel(FakeMovementsRepository())

        viewModel.loadNextPage()

        val state = viewModel.uiState.value
        assertEquals(40, state.movements.size)
        assertEquals(2, state.currentPage)
        assertEquals(40, state.movements.map { it.id }.distinct().size)
    }

    @Test
    fun detail_loadsMovement() {
        val viewModel = MovementDetailViewModel("mov-0001", FakeMovementsRepository())

        val state = viewModel.uiState.value
        assertTrue(state is MovementDetailUiState.Content)
        assertEquals("mov-0001", (state as MovementDetailUiState.Content).movement.id)
    }

    @Test
    fun firstPageError_stopsLoadingAndShowsRetryableError() {
        val repository = FakeMovementsRepository().apply { movementsFailure = AppException.Server(500) }
        val viewModel = MovementsViewModel(repository)

        val failed = viewModel.uiState.value
        // Antes del arreglo isLoading quedaba en true: la pantalla mostraba el spinner para siempre
        // y el botón "Reintentar" nunca aparecía.
        assertFalse(failed.isLoading)
        assertNotNull(failed.errorMessage)

        repository.movementsFailure = null
        viewModel.retry()

        val recovered = viewModel.uiState.value
        assertNull(recovered.errorMessage)
        assertFalse(recovered.isLoading)
        assertEquals(20, recovered.movements.size)
    }
}
