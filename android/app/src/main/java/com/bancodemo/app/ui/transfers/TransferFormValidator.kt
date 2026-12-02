package com.bancodemo.app.ui.transfers

import com.bancodemo.app.domain.NewScheduledTransfer
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Reglas del backend (TransferValidator.cs) replicadas para dar feedback inmediato sin ir a la red. */
object TransferRules {
    const val MIN_ALIAS_LENGTH = 3
    const val MAX_ALIAS_LENGTH = 60
    const val MAX_NOTE_LENGTH = 140
    val MAX_AMOUNT: BigDecimal = BigDecimal("5000")
}

data class TransferFormInput(
    val alias: String,
    val amount: String,
    val date: LocalDate?,
    val time: LocalTime?,
    val note: String,
)

data class TransferFormErrors(
    val alias: String? = null,
    val amount: String? = null,
    val schedule: String? = null,
    val note: String? = null,
) {
    val isEmpty: Boolean get() = alias == null && amount == null && schedule == null && note == null
}

sealed interface FormValidation {
    data class Valid(val transfer: NewScheduledTransfer) : FormValidation
    data class Invalid(val errors: TransferFormErrors) : FormValidation
}

object TransferFormValidator {

    private val amountPattern = Regex("""^\d+(?:[.,]\d+)?$""")

    fun validate(input: TransferFormInput, now: Instant, zone: ZoneId): FormValidation {
        val alias = input.alias.trim()
        val note = input.note.trim()

        val aliasError = if (alias.length !in TransferRules.MIN_ALIAS_LENGTH..TransferRules.MAX_ALIAS_LENGTH) {
            "El destinatario debe tener entre ${TransferRules.MIN_ALIAS_LENGTH} y ${TransferRules.MAX_ALIAS_LENGTH} caracteres."
        } else {
            null
        }
        val (amount, amountError) = parseAmount(input.amount)
        val (scheduledFor, scheduleError) = parseSchedule(input.date, input.time, now, zone)
        val noteError = if (note.length > TransferRules.MAX_NOTE_LENGTH) {
            "La descripción admite como máximo ${TransferRules.MAX_NOTE_LENGTH} caracteres."
        } else {
            null
        }

        val errors = TransferFormErrors(aliasError, amountError, scheduleError, noteError)
        if (!errors.isEmpty || amount == null || scheduledFor == null) return FormValidation.Invalid(errors)

        return FormValidation.Valid(
            NewScheduledTransfer(
                destinationAlias = alias,
                amount = amount,
                scheduledFor = scheduledFor,
                note = note.ifEmpty { null },
            ),
        )
    }

    private fun parseAmount(raw: String): Pair<BigDecimal?, String?> {
        val text = raw.trim()
        if (text.isEmpty()) return null to "Ingresa el monto."
        if (!amountPattern.matches(text)) return null to "Ingresa un número válido, por ejemplo 15.25."
        val value = BigDecimal(text.replace(',', '.'))
        return when {
            value.signum() <= 0 -> null to "El monto debe ser mayor que 0."
            value.stripTrailingZeros().scale() > 2 -> null to "El monto admite como máximo 2 decimales."
            value > TransferRules.MAX_AMOUNT -> null to "El monto no puede superar 5000.00 USD."
            else -> value.setScale(2) to null
        }
    }

    private fun parseSchedule(
        date: LocalDate?,
        time: LocalTime?,
        now: Instant,
        zone: ZoneId,
    ): Pair<Instant?, String?> {
        if (date == null || time == null) return null to "Selecciona la fecha y la hora."
        val instant = LocalDateTime.of(date, time).atZone(zone).toInstant()
        if (!instant.isAfter(now)) return null to "La fecha y hora deben ser futuras."
        return instant to null
    }
}
