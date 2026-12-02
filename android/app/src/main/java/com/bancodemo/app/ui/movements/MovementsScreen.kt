package com.bancodemo.app.ui.movements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bancodemo.app.domain.AccountSummary
import com.bancodemo.app.domain.Movement
import com.bancodemo.app.domain.MovementFilter
import com.bancodemo.app.domain.MovementKind
import com.bancodemo.app.ui.Formatters
import com.bancodemo.app.ui.theme.CreditColor

/** Punto de entrada con ViewModel; delega el dibujo en [MovementsScreen]. */
@Composable
fun MovementsScreenHost(
    viewModel: MovementsViewModel,
    onOpenDetail: (String) -> Unit,
    onBack: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MovementsScreen(
        state = state,
        onFilterSelected = viewModel::onFilterSelected,
        onRetry = viewModel::retry,
        onLoadMore = viewModel::loadNextPage,
        onRefreshSummary = viewModel::refreshSummary,
        onOpenDetail = onOpenDetail,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementsScreen(
    state: MovementsUiState,
    onFilterSelected: (MovementFilter) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onRefreshSummary: () -> Unit,
    onOpenDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Movimientos") },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("movements-list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "summary") {
                AccountSummaryCard(
                    summary = state.summary,
                    isLoading = state.isSummaryLoading,
                    error = state.summaryError,
                    onShown = onRefreshSummary,
                    onRetry = onRefreshSummary,
                )
            }
            item(key = "filters") {
                FilterRow(selected = state.selectedFilter, onFilterSelected = onFilterSelected)
            }

            when {
                state.isLoading -> item(key = "loading") { CenteredBox { CircularProgressIndicator() } }

                state.errorMessage != null -> item(key = "error") {
                    MessageWithAction(message = state.errorMessage, actionLabel = "Reintentar", onAction = onRetry)
                }

                state.movements.isEmpty() -> item(key = "empty") {
                    CenteredBox { Text("No hay movimientos para este filtro.") }
                }

                else -> {
                    itemsIndexed(state.movements, key = { index, _ -> index }) { _, movement ->
                        MovementRow(movement = movement, onOpenDetail = { onOpenDetail(movement.id) })
                    }
                    item(key = "footer") {
                        ListFooter(
                            hasNextPage = state.hasNextPage,
                            isLoadingMore = state.isLoadingMore,
                            error = state.loadMoreError,
                            onLoadMore = onLoadMore,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountSummaryCard(
    summary: AccountSummary?,
    isLoading: Boolean,
    error: String?,
    onShown: () -> Unit,
    onRetry: () -> Unit,
) {
    // Mantiene el saldo al día cada vez que la tarjeta se muestra.
    LaunchedEffect(Unit) { onShown() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(summary?.alias ?: "Cuenta", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            when {
                summary != null -> {
                    Text("Saldo disponible", style = MaterialTheme.typography.labelMedium)
                    Text(
                        Formatters.money(summary.availableBalance, summary.currency),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("available-balance"),
                    )
                    Text(
                        "Actualizado: ${Formatters.dateTime(summary.lastUpdated)}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                isLoading -> CircularProgressIndicator(Modifier.size(24.dp))

                error != null -> {
                    Text(error, style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onRetry) { Text("Reintentar") }
                }
            }
        }
    }
}

@Composable
private fun FilterRow(selected: MovementFilter, onFilterSelected: (MovementFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MovementFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onFilterSelected(filter) },
                label = { Text(filter.label) },
            )
        }
    }
}

@Composable
private fun MovementRow(movement: Movement, onOpenDetail: () -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Card(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("movement-row"),
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
        ),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(movement.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        movement.merchant ?: "Sin comercio asociado",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(Formatters.dateTime(movement.occurredAt), style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    Formatters.money(movement.amount, movement.currency, showPlusSign = true),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (movement.kind == MovementKind.CREDIT) CreditColor else MaterialTheme.colorScheme.onSurface,
                )
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                Text(movement.description, style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onOpenDetail) { Text("Ver detalle") }
            }
        }
    }
}

@Composable
private fun ListFooter(hasNextPage: Boolean, isLoadingMore: Boolean, error: String?, onLoadMore: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            isLoadingMore -> CircularProgressIndicator(Modifier.size(28.dp))
            error != null -> MessageWithAction(message = error, actionLabel = "Reintentar", onAction = onLoadMore)
            hasNextPage -> OutlinedButton(onClick = onLoadMore) { Text("Cargar más") }
            else -> Text("No hay más movimientos", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
internal fun MessageWithAction(message: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onAction) { Text(actionLabel) }
    }
}

@Composable
private fun CenteredBox(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}
