package com.bancodemo.app

import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.ScheduledTransfersRepository
import com.bancodemo.app.domain.NewScheduledTransfer
import com.bancodemo.app.domain.ScheduledTransfer
import com.bancodemo.app.domain.ScheduledTransfersPage
import com.bancodemo.app.domain.TransferFilter
import com.bancodemo.app.domain.TransferStatus
import java.math.BigDecimal
import java.time.Instant

object TransferFixtures {
    fun transfer(n: Int, status: TransferStatus = TransferStatus.PENDING) = ScheduledTransfer(
        id = "trf-%04d".format(n),
        destinationAlias = "Cuenta simulada $n",
        amount = BigDecimal("10.00").add(BigDecimal(n)),
        currency = "USD",
        scheduledFor = Instant.parse("2027-01-15T10:00:00Z").plusSeconds(n * 3600L),
        note = if (n % 2 == 0) null else "Nota $n",
        status = status,
    )
}

class FakeScheduledTransfersRepository(
    var transfers: MutableList<ScheduledTransfer> = (1..25).map { TransferFixtures.transfer(it) }.toMutableList(),
) : ScheduledTransfersRepository {
    /** Si no es nulo, toda llamada lo lanza. */
    var failure: AppException? = null
    /** Si no es nulo, solo [cancel] lo lanza. */
    var cancelFailure: AppException? = null
    var createCalls = mutableListOf<NewScheduledTransfer>()
    var listCalls = mutableListOf<Pair<TransferFilter, Int>>()

    override suspend fun list(filter: TransferFilter, page: Int, pageSize: Int): ScheduledTransfersPage {
        listCalls += filter to page
        failure?.let { throw it }
        val filtered = transfers.filter {
            when (filter) {
                TransferFilter.ALL -> true
                TransferFilter.PENDING -> it.status == TransferStatus.PENDING
                TransferFilter.CANCELED -> it.status == TransferStatus.CANCELED
            }
        }
        val items = filtered.drop((page - 1) * pageSize).take(pageSize)
        return ScheduledTransfersPage(items, page, filtered.size, filtered.size > page * pageSize)
    }

    override suspend fun get(id: String): ScheduledTransfer {
        failure?.let { throw it }
        return transfers.firstOrNull { it.id == id } ?: throw AppException.NotFound("No existe '$id'.")
    }

    override suspend fun create(transfer: NewScheduledTransfer): ScheduledTransfer {
        createCalls += transfer
        failure?.let { throw it }
        val created = ScheduledTransfer(
            id = "trf-%04d".format(transfers.size + 1),
            destinationAlias = transfer.destinationAlias,
            amount = transfer.amount,
            currency = "USD",
            scheduledFor = transfer.scheduledFor,
            note = transfer.note,
            status = TransferStatus.PENDING,
        )
        transfers += created
        return created
    }

    override suspend fun cancel(id: String): ScheduledTransfer {
        cancelFailure?.let { throw it }
        failure?.let { throw it }
        val index = transfers.indexOfFirst { it.id == id }
        if (index < 0) throw AppException.NotFound("No existe '$id'.")
        val canceled = transfers[index].copy(status = TransferStatus.CANCELED)
        transfers[index] = canceled
        return canceled
    }
}
