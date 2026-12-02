package com.bancodemo.app.ui.home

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import com.bancodemo.app.domain.HomeOverview
import com.bancodemo.app.ui.Formatters
import com.bancodemo.app.ui.movements.MessageWithAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenMovements: () -> Unit,
    onOpenTransfers: () -> Unit,
    onOpenSection: (HomeSection) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Inicio") }) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val error = state.errorMessage
            val overview = state.overview
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                error != null -> MessageWithAction(
                    message = error,
                    actionLabel = "Reintentar",
                    onAction = viewModel::load,
                )
                overview != null -> HomeContent(
                    overview = overview,
                    onOpenMovements = onOpenMovements,
                    onOpenTransfers = onOpenTransfers,
                    onOpenSection = onOpenSection,
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    overview: HomeOverview,
    onOpenMovements: () -> Unit,
    onOpenTransfers: () -> Unit,
    onOpenSection: (HomeSection) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(overview.greeting, style = MaterialTheme.typography.titleLarge)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Saldo disponible", style = MaterialTheme.typography.labelMedium)
                Text(
                    Formatters.money(overview.availableBalance, overview.currency),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "${overview.recentCount} movimientos en los últimos 7 días",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onOpenMovements, modifier = Modifier.weight(1f)) { Text("Movimientos") }
            Button(onClick = onOpenTransfers, modifier = Modifier.weight(1f)) { Text("Transferencias") }
        }
        Text("Más para ti", style = MaterialTheme.typography.titleMedium)
        HomeSection.entries.forEach { section ->
            OutlinedCard(onClick = { onOpenSection(section) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(section.title, style = MaterialTheme.typography.titleSmall)
                    Text(section.subtitle, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
