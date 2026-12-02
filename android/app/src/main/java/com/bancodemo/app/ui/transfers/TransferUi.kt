package com.bancodemo.app.ui.transfers

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.bancodemo.app.domain.TransferStatus

fun TransferStatus.label(): String = when (this) {
    TransferStatus.PENDING -> "Pendiente"
    TransferStatus.CANCELED -> "Cancelada"
}

@Composable
fun TransferStatus.color(): Color = when (this) {
    TransferStatus.PENDING -> MaterialTheme.colorScheme.primary
    TransferStatus.CANCELED -> MaterialTheme.colorScheme.error
}

@Composable
fun StatusLabel(status: TransferStatus) {
    Text(status.label(), style = MaterialTheme.typography.labelLarge, color = status.color())
}
