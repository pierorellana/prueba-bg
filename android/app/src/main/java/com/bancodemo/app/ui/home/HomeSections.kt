package com.bancodemo.app.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.HomeRepository
import com.bancodemo.app.data.userMessage
import com.bancodemo.app.ui.Formatters
import com.bancodemo.app.ui.movements.MessageWithAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class HomeSection(val title: String, val subtitle: String) {
    OFFERS("Ofertas", "Beneficios disponibles para tu cuenta"),
    NOTIFICATIONS("Notificaciones", "Avisos y novedades"),
    INSIGHTS("Análisis de gastos", "Promedio mensual por categoría"),
    PREFERENCES("Preferencias", "Configuración de la aplicación"),
}

data class SectionRow(val key: String, val title: String, val detail: String)

sealed interface SectionUiState {
    data object Loading : SectionUiState
    data class Content(val rows: List<SectionRow>) : SectionUiState
    data class Error(val message: String) : SectionUiState
}

class HomeSectionViewModel(
    private val section: HomeSection,
    private val repository: HomeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SectionUiState>(SectionUiState.Loading)
    val uiState: StateFlow<SectionUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = SectionUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                SectionUiState.Content(rowsFor(section))
            } catch (e: AppException) {
                SectionUiState.Error(e.userMessage())
            }
        }
    }

    private suspend fun rowsFor(section: HomeSection): List<SectionRow> = when (section) {
        HomeSection.OFFERS -> repository.offers().map { SectionRow(it.id, it.title, it.description) }
        HomeSection.NOTIFICATIONS -> repository.notifications().map {
            SectionRow(it.id, it.title, if (it.read) "Leída" else "No leída")
        }
        HomeSection.INSIGHTS -> repository.insights().map {
            SectionRow(it.category, it.category, Formatters.money(it.monthlyAmount, "USD"))
        }
        HomeSection.PREFERENCES -> repository.preferences().let {
            listOf(
                SectionRow("theme", "Tema", it.theme),
                SectionRow("showAmounts", "Mostrar montos", if (it.showAmounts) "Sí" else "No"),
            )
        }
    }

    companion object {
        fun factory(section: HomeSection, repository: HomeRepository): ViewModelProvider.Factory =
            viewModelFactory { initializer { HomeSectionViewModel(section, repository) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeSectionScreen(section: HomeSection, viewModel: HomeSectionViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(section.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when (val current = state) {
                SectionUiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                is SectionUiState.Error ->
                    MessageWithAction(message = current.message, actionLabel = "Reintentar", onAction = viewModel::load)
                is SectionUiState.Content -> LazyColumn(contentPadding = PaddingValues(16.dp)) {
                    items(current.rows, key = { it.key }) { row ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        ) {
                            Text(row.title, style = MaterialTheme.typography.titleSmall)
                            Text(row.detail, style = MaterialTheme.typography.bodySmall)
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
