package com.bancodemo.app.ui.transfers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bancodemo.app.domain.ScheduledTransfer
import com.bancodemo.app.domain.TransferStatus
import com.bancodemo.app.ui.Formatters
import com.bancodemo.app.ui.movements.MessageWithAction

@Composable
fun TransferDetailScreenHost(
    viewModel: TransferDetailViewModel,
    onChanged: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Avisa a la lista (una sola vez) de que debe recargarse al volver.
    LaunchedEffect(state.changed) {
        if (state.changed) onChanged()
    }

    TransferDetailScreen(state = state, onRetry = viewModel::load, onCancel = viewModel::cancel, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferDetailScreen(
    state: TransferDetailUiState,
    onRetry: () -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Detalle de transferencia") },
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
            val transfer = state.transfer
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.errorMessage != null -> MessageWithAction(
                    message = state.errorMessage,
                    actionLabel = "Reintentar",
                    onAction = onRetry,
                )
                transfer != null -> TransferDetailContent(transfer = transfer, state = state, onCancel = onCancel)
            }
        }
    }
}

@Composable
fun TransferDetailContent(
    transfer: ScheduledTransfer,
    state: TransferDetailUiState,
    onCancel: () -> Unit,
) {
    var confirming by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            Formatters.money(transfer.amount, transfer.currency),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("detail-amount"),
        )
        StatusLabel(transfer.status)
        Spacer(Modifier.height(12.dp))

        DetailRow("Destinatario", transfer.destinationAlias)
        DetailRow("Fecha programada", Formatters.dateTime(transfer.scheduledFor))
        DetailRow("Descripción", transfer.note ?: "Sin descripción")
        DetailRow("Referencia", transfer.id)

        state.actionMessage?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                color = if (state.actionIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("detail-action-message"),
            )
        }

        if (transfer.status == TransferStatus.PENDING) {
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { confirming = true },
                enabled = !state.isCanceling,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cancel-button"),
            ) {
                if (state.isCanceling) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Cancelar transferencia")
                }
            }
        }
    }

    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("¿Cancelar transferencia?") },
            text = { Text("Se cancelará la transferencia a ${transfer.destinationAlias}. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirming = false
                    onCancel()
                }) { Text("Sí, cancelar") }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Volver") } },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.4f))
            Text(value, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(0.6f))
        }
        HorizontalDivider()
    }
}
