package com.bancodemo.app.data

import com.bancodemo.app.data.remote.BancoDemoApi
import com.bancodemo.app.domain.NewScheduledTransfer
import com.bancodemo.app.domain.ScheduledTransfer
import com.bancodemo.app.domain.ScheduledTransfersPage
import com.bancodemo.app.domain.TransferFilter

interface ScheduledTransfersRepository {
    suspend fun list(filter: TransferFilter, page: Int, pageSize: Int = DEFAULT_PAGE_SIZE): ScheduledTransfersPage
    suspend fun get(id: String): ScheduledTransfer
    suspend fun create(transfer: NewScheduledTransfer): ScheduledTransfer
    suspend fun cancel(id: String): ScheduledTransfer

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}

class DefaultScheduledTransfersRepository(private val api: BancoDemoApi) : ScheduledTransfersRepository {

    override suspend fun list(filter: TransferFilter, page: Int, pageSize: Int): ScheduledTransfersPage =
        apiCall { api.getScheduledTransfers(page = page, pageSize = pageSize, status = filter.query).toTransfersPage() }

    override suspend fun get(id: String): ScheduledTransfer =
        apiCall { api.getScheduledTransfer(id).toDomain() }

    override suspend fun create(transfer: NewScheduledTransfer): ScheduledTransfer =
        apiCall { api.createScheduledTransfer(transfer.toRequestDto()).toDomain() }

    override suspend fun cancel(id: String): ScheduledTransfer =
        apiCall { api.cancelScheduledTransfer(id).toDomain() }
}
