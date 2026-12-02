package com.bancodemo.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bancodemo.app.domain.Movement
import com.bancodemo.app.domain.MovementKind
import com.bancodemo.app.ui.movements.MovementDetailContent
import com.bancodemo.app.ui.theme.BancoDemoTheme
import com.bancodemo.app.domain.ScheduledTransfer
import com.bancodemo.app.domain.TransferStatus
import com.bancodemo.app.ui.transfers.ScheduledTransfersScreen
import com.bancodemo.app.ui.transfers.ScheduledTransfersUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class ScreensSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun transfersScreen(state: ScheduledTransfersUiState) {
        composeRule.setContent {
            BancoDemoTheme {
                ScheduledTransfersScreen(
                    state = state,
                    onFilterSelected = {},
                    onRetry = {},
                    onLoadMore = {},
                    onOpenDetail = {},
                    onCreate = {},
                    onBack = {},
                )
            }
        }
    }

    @Test
    fun scheduledTransfers_showsTransfer() {
        val transfer = ScheduledTransfer(
            id = "trf-0001",
            destinationAlias = "Proveedor ficticio",
            amount = BigDecimal("22.25"),
            currency = "USD",
            scheduledFor = Instant.parse("2027-01-15T10:00:00Z"),
            note = null,
            status = TransferStatus.PENDING,
        )

        transfersScreen(ScheduledTransfersUiState(transfers = listOf(transfer), isLoading = false))

        composeRule.onNodeWithText("Proveedor ficticio").assertIsDisplayed()
        composeRule.onNodeWithText("$22.25").assertIsDisplayed()
        composeRule.onNodeWithText("Pendiente").assertIsDisplayed()
    }

    @Test
    fun scheduledTransfers_emptyState_showsMessage() {
        transfersScreen(ScheduledTransfersUiState(isLoading = false))

        composeRule.onNodeWithText("Aún no tienes transferencias programadas.", substring = true).assertIsDisplayed()
    }

    @Test
    fun movementDetail_showsMerchant() {
        val movement = Movement(
            id = "mov-0001",
            title = "Compra de prueba",
            merchant = "Farmacia Demo",
            amount = BigDecimal("-24.35"),
            currency = "USD",
            kind = MovementKind.DEBIT,
            occurredAt = Instant.parse("2026-11-15T14:35:00Z"),
            status = "posted",
            description = "Transacción sintética de demostración",
        )

        composeRule.setContent { BancoDemoTheme { MovementDetailContent(movement) } }

        composeRule.onNodeWithText("Farmacia Demo").assertIsDisplayed()
        composeRule.onNodeWithText("-$24.35").assertIsDisplayed()
    }
}
