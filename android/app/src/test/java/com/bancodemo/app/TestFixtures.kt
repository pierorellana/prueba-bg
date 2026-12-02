package com.bancodemo.app

import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.MovementsRepository
import com.bancodemo.app.domain.AccountSummary
import com.bancodemo.app.domain.Movement
import com.bancodemo.app.domain.MovementFilter
import com.bancodemo.app.domain.MovementKind
import com.bancodemo.app.domain.MovementsPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import java.math.BigDecimal
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

object Fixtures {
    val summary = AccountSummary(
        accountId = "demo",
        alias = "Cuenta de prueba",
        currency = "USD",
        availableBalance = BigDecimal("1520.40"),
        lastUpdated = Instant.parse("2026-11-15T14:35:00Z"),
    )

    /** 45 movimientos sintéticos: múltiplos de 3 son ingresos. */
    val movements: List<Movement> = (1..45).map { n ->
        val credit = n % 3 == 0
        Movement(
            id = "mov-%04d".format(n),
            title = if (credit) "Depósito de prueba" else "Compra de prueba",
            merchant = "Comercio Demo $n",
            amount = if (credit) BigDecimal("10.00") else BigDecimal("-5.25"),
            currency = "USD",
            kind = if (credit) MovementKind.CREDIT else MovementKind.DEBIT,
            occurredAt = Instant.parse("2026-11-15T14:35:00Z").minusSeconds(n * 3600L),
            status = "posted",
            description = "Transacción sintética de demostración",
        )
    }
}

class FakeMovementsRepository(
    private val movements: List<Movement> = Fixtures.movements,
) : MovementsRepository {
    /** Si no es nulo, [getMovements] lo lanza. */
    var movementsFailure: AppException? = null
    var summaryCalls = 0
        private set
    val movementCalls = mutableListOf<Pair<MovementFilter, Int>>()

    override suspend fun getAccountSummary(): AccountSummary {
        summaryCalls++
        return Fixtures.summary
    }

    override suspend fun getMovements(filter: MovementFilter, page: Int, pageSize: Int): MovementsPage {
        movementCalls += filter to page
        movementsFailure?.let { throw it }
        val filtered = movements.filter {
            when (filter) {
                MovementFilter.ALL -> true
                MovementFilter.CREDIT -> it.kind == MovementKind.CREDIT
                MovementFilter.DEBIT -> it.kind == MovementKind.DEBIT
            }
        }
        val items = filtered.drop((page - 1) * pageSize).take(pageSize)
        return MovementsPage(items, page, filtered.size, filtered.size > page * pageSize)
    }

    override suspend fun getMovement(id: String): Movement = movements.first { it.id == id }
}
