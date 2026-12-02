package com.bancodemo.app.ui

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatters {
    private val spanish: Locale = Locale.forLanguageTag("es-EC")
    private val dateTime: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", spanish).withZone(ZoneId.systemDefault())

    /** "$1,520.40" / "-$24.35" / "+$238.57" (con signo explícito si [showPlusSign]). */
    fun money(amount: BigDecimal, currency: String, showPlusSign: Boolean = false): String {
        val format = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
        val symbol = if (currency == "USD") "$" else "$currency "
        val sign = when {
            amount.signum() < 0 -> "-"
            showPlusSign && amount.signum() > 0 -> "+"
            else -> ""
        }
        return sign + symbol + format.format(amount.abs())
    }

    fun dateTime(instant: Instant): String = dateTime.format(instant)

    private val dateOnly: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", spanish)
    private val timeOnly: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", spanish)

    fun date(date: LocalDate): String = dateOnly.format(date)

    fun time(time: LocalTime): String = timeOnly.format(time)
}
