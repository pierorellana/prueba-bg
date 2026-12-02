package com.bancodemo.app.data

import com.bancodemo.app.data.remote.AccountSummaryDto
import com.bancodemo.app.data.remote.CreateScheduledTransferRequestDto
import com.bancodemo.app.data.remote.MovementDto
import com.bancodemo.app.data.remote.PagedResponseDto
import com.bancodemo.app.data.remote.ScheduledTransferDto
import com.bancodemo.app.data.remote.ScheduledTransferStatus
import com.bancodemo.app.domain.AccountSummary
import com.bancodemo.app.domain.Movement
import com.bancodemo.app.domain.MovementKind
import com.bancodemo.app.domain.MovementsPage
import com.bancodemo.app.domain.NewScheduledTransfer
import com.bancodemo.app.domain.ScheduledTransfer
import com.bancodemo.app.domain.ScheduledTransfersPage
import com.bancodemo.app.domain.TransferStatus
import java.math.BigDecimal
import java.time.Instant
import java.time.temporal.ChronoUnit

fun AccountSummaryDto.toDomain() = AccountSummary(
    accountId = accountId,
    alias = accountAlias,
    currency = currency,
    availableBalance = BigDecimal(availableBalance),
    lastUpdated = Instant.parse(lastUpdatedUtc),
)

fun MovementDto.toDomain() = Movement(
    id = id,
    title = title,
    merchant = merchant,
    amount = BigDecimal(amount),
    currency = currency,
    kind = if (kind == "credit") MovementKind.CREDIT else MovementKind.DEBIT,
    occurredAt = Instant.parse(occurredAtUtc),
    status = status,
    description = description,
)

fun PagedResponseDto<MovementDto>.toDomain() = MovementsPage(
    items = items.map { it.toDomain() },
    page = page,
    totalItems = totalItems,
    hasNextPage = hasNextPage,
)

fun ScheduledTransferDto.toDomain() = ScheduledTransfer(
    id = id,
    destinationAlias = destinationAlias,
    amount = BigDecimal(amount),
    currency = currency,
    scheduledFor = Instant.parse(scheduledForUtc),
    note = note,
    status = when (status) {
        ScheduledTransferStatus.PENDING -> TransferStatus.PENDING
        ScheduledTransferStatus.CANCELED -> TransferStatus.CANCELED
        else -> throw IllegalArgumentException("Estado de transferencia desconocido: $status")
    },
)

// Nombre distinto a toDomain(): ambos PagedResponseDto<...> tendrían la misma firma tras el borrado de tipos.
fun PagedResponseDto<ScheduledTransferDto>.toTransfersPage() = ScheduledTransfersPage(
    items = items.map { it.toDomain() },
    page = page,
    totalItems = totalItems,
    hasNextPage = hasNextPage,
)

/** Monto con exactamente 2 decimales y fecha ISO 8601 UTC sin fracciones, como exige el backend. */
fun NewScheduledTransfer.toRequestDto() = CreateScheduledTransferRequestDto(
    destinationAlias = destinationAlias,
    amount = amount.setScale(2).toPlainString(),
    currency = "USD",
    scheduledForUtc = scheduledFor.truncatedTo(ChronoUnit.SECONDS).toString(),
    note = note,
)
