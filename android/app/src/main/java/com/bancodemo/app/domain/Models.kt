package com.bancodemo.app.domain

import java.math.BigDecimal
import java.time.Instant

data class AccountSummary(
    val accountId: String,
    val alias: String,
    val currency: String,
    val availableBalance: BigDecimal,
    val lastUpdated: Instant,
)

enum class MovementKind { CREDIT, DEBIT }

enum class MovementFilter(val query: String, val label: String) {
    ALL("all", "Todos"),
    CREDIT("credit", "Ingresos"),
    DEBIT("debit", "Egresos"),
}

data class Movement(
    val id: String,
    val title: String,
    val merchant: String?,
    val amount: BigDecimal,
    val currency: String,
    val kind: MovementKind,
    val occurredAt: Instant,
    val status: String,
    val description: String,
)

data class MovementsPage(
    val items: List<Movement>,
    val page: Int,
    val totalItems: Int,
    val hasNextPage: Boolean,
) {
    companion object {
        fun empty(page: Int) = MovementsPage(emptyList(), page, 0, false)
    }
}

data class HomeOverview(
    val greeting: String,
    val availableBalance: BigDecimal,
    val currency: String,
    val recentCount: Int,
)

data class Offer(val id: String, val title: String, val description: String)

data class Notification(val id: String, val title: String, val read: Boolean)

data class Insight(val category: String, val monthlyAmount: BigDecimal)

data class Preferences(val theme: String, val showAmounts: Boolean)

// --- Transferencias programadas ---

enum class TransferStatus { PENDING, CANCELED }

enum class TransferFilter(val query: String, val label: String) {
    ALL("all", "Todas"),
    PENDING("pending", "Pendientes"),
    CANCELED("canceled", "Canceladas"),
}

data class ScheduledTransfer(
    val id: String,
    val destinationAlias: String,
    val amount: BigDecimal,
    val currency: String,
    val scheduledFor: Instant,
    val note: String?,
    val status: TransferStatus,
)

data class ScheduledTransfersPage(
    val items: List<ScheduledTransfer>,
    val page: Int,
    val totalItems: Int,
    val hasNextPage: Boolean,
)

/** Datos ya validados para crear una transferencia (la moneda siempre es USD). */
data class NewScheduledTransfer(
    val destinationAlias: String,
    val amount: BigDecimal,
    val scheduledFor: Instant,
    val note: String?,
)
