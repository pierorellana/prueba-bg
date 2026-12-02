package com.bancodemo.app.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class AccountSummaryDto(
    val accountId: String,
    val accountAlias: String,
    val currency: String,
    val availableBalance: String,
    val lastUpdatedUtc: String,
)

@Serializable
data class MovementDto(
    val id: String,
    val title: String,
    val merchant: String? = null,
    val amount: String,
    val currency: String,
    val kind: String,
    val occurredAtUtc: String,
    val status: String,
    val description: String,
)

@Serializable
data class PagedResponseDto<T>(
    val items: List<T>,
    val page: Int,
    val pageSize: Int,
    val totalItems: Int,
    val hasNextPage: Boolean,
)

/** Transferencia programada tal como la expone `GET/POST /api/scheduled-transfers`. */
@Serializable
data class ScheduledTransferDto(
    val id: String,
    val destinationAlias: String,
    /** Decimal en texto, p. ej. "15.25". Convertir con BigDecimal, nunca Double. */
    val amount: String,
    val currency: String,
    /** ISO 8601 UTC, p. ej. "2027-01-15T10:00:00Z". */
    val scheduledForUtc: String,
    val note: String? = null,
    /** "pending" o "canceled". */
    val status: String,
)

/** Cuerpo de `POST /api/scheduled-transfers`. */
@Serializable
data class CreateScheduledTransferRequestDto(
    val destinationAlias: String,
    val amount: String,
    val currency: String,
    val scheduledForUtc: String,
    val note: String? = null,
)

@Serializable
data class ApiErrorDto(
    val code: String,
    val message: String,
    val traceId: String? = null,
)

object ScheduledTransferStatus {
    const val PENDING = "pending"
    const val CANCELED = "canceled"
}

object ApiErrorCodes {
    const val VALIDATION_ERROR = "VALIDATION_ERROR"
    const val NOT_FOUND = "NOT_FOUND"
    const val TRANSFER_ALREADY_CANCELED = "TRANSFER_ALREADY_CANCELED"
}

@Serializable
data class LoginRequestDto(val username: String, val password: String)

@Serializable
data class DemoUserDto(val id: String, val displayName: String)

@Serializable
data class LoginResponseDto(val accessToken: String, val user: DemoUserDto)

@Serializable
data class HomeOverviewDto(
    val greeting: String,
    val availableBalance: String,
    val currency: String,
    val recentCount: Int,
)

@Serializable
data class ItemsResponseDto<T>(val items: List<T>)

@Serializable
data class OfferDto(val id: String, val title: String, val description: String)

@Serializable
data class NotificationDto(val id: String, val title: String, val read: Boolean)

@Serializable
data class InsightDto(val category: String, val monthlyAmount: String)

@Serializable
data class PreferencesDto(val theme: String, val showAmounts: Boolean)
