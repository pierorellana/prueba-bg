package com.bancodemo.app.ui.transfers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bancodemo.app.domain.ScheduledTransfer
import com.bancodemo.app.domain.TransferFilter
import com.bancodemo.app.ui.Formatters
import com.bancodemo.app.ui.movements.MessageWithAction

/**
 * Punto de entrada con ViewModel. [message] es un aviso de una sola vez (p. ej. "Transferencia creada")
 * que llega desde otra pantalla; [onMessageShown] lo consume.
 */
@Composable
fun ScheduledTransfersScreenHost(
    viewModel: ScheduledTransfersViewModel,
    message: String?,
    onMessageShown: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onCreate: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    ScheduledTransfersScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onFilterSelected = viewModel::onFilterSelected,
        onRetry = viewModel::refresh,
        onLoadMore = viewModel::loadNextPage,
        onOpenDetail = onOpenDetail,
        onCreate = onCreate,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledTransfersScreen(
    state: ScheduledTransfersUiState,
    onFilterSelected: (TransferFilter) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onCreate: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Transferencias programadas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nueva") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            FilterRow(
                selected = state.selectedFilter,
                onFilterSelected = onFilterSelected,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            when {
                state.isLoading -> CenteredBox { CircularProgressIndicator() }

                state.errorMessage != null ->
                    MessageWithAction(message = state.errorMessage, actionLabel = "Reintentar", onAction = onRetry)

                state.transfers.isEmpty() -> CenteredBox {
                    Text(
                        emptyMessage(state.selectedFilter),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("transfers-empty"),
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("transfers-list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.transfers, key = { it.id }) { transfer ->
                        TransferRow(transfer = transfer, onClick = { onOpenDetail(transfer.id) })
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

private fun emptyMessage(filter: TransferFilter): String = when (filter) {
    TransferFilter.ALL -> "Aún no tienes transferencias programadas.\nToca «Nueva» para crear una."
    TransferFilter.PENDING -> "No tienes transferencias pendientes."
    TransferFilter.CANCELED -> "No tienes transferencias canceladas."
}

@Composable
private fun FilterRow(
    selected: TransferFilter,
    onFilterSelected: (TransferFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TransferFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onFilterSelected(filter) },
                label = { Text(filter.label) },
            )
        }
    }
}

@Composable
private fun TransferRow(transfer: ScheduledTransfer, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transfer-row"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(transfer.destinationAlias, style = MaterialTheme.typography.titleSmall)
                Text(Formatters.dateTime(transfer.scheduledFor), style = MaterialTheme.typography.bodySmall)
                StatusLabel(transfer.status)
            }
            Text(
                Formatters.money(transfer.amount, transfer.currency),
                style = MaterialTheme.typography.titleMedium,
            )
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
            else -> Text("No hay más transferencias", style = MaterialTheme.typography.bodySmall)
        }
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
