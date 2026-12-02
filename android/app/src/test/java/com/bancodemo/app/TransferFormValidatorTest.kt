package com.bancodemo.app

import com.bancodemo.app.ui.transfers.FormValidation
import com.bancodemo.app.ui.transfers.TransferFormInput
import com.bancodemo.app.ui.transfers.TransferFormValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class TransferFormValidatorTest {

    private val now = Instant.parse("2026-11-20T12:00:00Z")
    private val zone = ZoneOffset.UTC

    private fun input(
        alias: String = "Cuenta simulada",
        amount: String = "15.25",
        date: LocalDate? = LocalDate.of(2026, 11, 25),
        time: LocalTime? = LocalTime.of(10, 0),
        note: String = "",
    ) = TransferFormInput(alias, amount, date, time, note)

    private fun invalid(input: TransferFormInput) =
        (TransferFormValidator.validate(input, now, zone) as FormValidation.Invalid).errors

    @Test
    fun validForm_buildsTransferWithTrimmedAliasAndNullNote() {
        val result = TransferFormValidator.validate(input(alias = "  Proveedor  ", note = "   "), now, zone)

        val transfer = (result as FormValidation.Valid).transfer
        assertEquals("Proveedor", transfer.destinationAlias)
        assertEquals(BigDecimal("15.25"), transfer.amount)
        assertEquals(Instant.parse("2026-11-25T10:00:00Z"), transfer.scheduledFor)
        assertNull(transfer.note)
    }

    @Test
    fun commaDecimalSeparator_isAccepted() {
        val transfer = (TransferFormValidator.validate(input(amount = "15,5"), now, zone) as FormValidation.Valid).transfer

        assertEquals(BigDecimal("15.50"), transfer.amount)
    }

    @Test
    fun shortAlias_isRejected() {
        assertNotNull(invalid(input(alias = "ab")).alias)
    }

    @Test
    fun invalidAmounts_areRejected() {
        listOf("", "abc", "0", "0.00", "-5", "1e3", "10.123", "5000.01", "1,2,3").forEach { amount ->
            assertNotNull("monto '$amount' debería ser inválido", invalid(input(amount = amount)).amount)
        }
    }

    @Test
    fun maxAmount_isAccepted() {
        assertTrue(TransferFormValidator.validate(input(amount = "5000"), now, zone) is FormValidation.Valid)
    }

    @Test
    fun missingOrPastSchedule_isRejected() {
        assertNotNull(invalid(input(date = null)).schedule)
        assertNotNull(invalid(input(time = null)).schedule)
        assertNotNull(invalid(input(date = LocalDate.of(2026, 11, 20), time = LocalTime.of(11, 0))).schedule)
    }

    @Test
    fun longNote_isRejected() {
        assertNotNull(invalid(input(note = "x".repeat(141))).note)
    }
}
