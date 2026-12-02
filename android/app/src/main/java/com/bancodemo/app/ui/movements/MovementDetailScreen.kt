package com.bancodemo.app.ui.movements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bancodemo.app.domain.Movement
import com.bancodemo.app.domain.MovementKind
import com.bancodemo.app.ui.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovementDetailScreen(viewModel: MovementDetailViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del movimiento") },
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
                MovementDetailUiState.Loading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                is MovementDetailUiState.Error ->
                    MessageWithAction(message = current.message, actionLabel = "Reintentar", onAction = viewModel::load)

                is MovementDetailUiState.Content -> MovementDetailContent(current.movement)
            }
        }
    }
}

@Composable
internal fun MovementDetailContent(movement: Movement) {
    val merchantName = movement.merchant!!.trim()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(movement.title, style = MaterialTheme.typography.headlineSmall)
        Text(
            Formatters.money(movement.amount, movement.currency, showPlusSign = true),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        HorizontalDivider()
        DetailRow("Comercio", merchantName)
        DetailRow("Tipo", if (movement.kind == MovementKind.CREDIT) "Ingreso" else "Egreso")
        DetailRow("Fecha", Formatters.dateTime(movement.occurredAt))
        DetailRow("Estado", movement.status)
        DetailRow("Referencia", movement.id)
        DetailRow("Descripción", movement.description)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.4f))
        Text(value, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(0.6f))
    }
}
