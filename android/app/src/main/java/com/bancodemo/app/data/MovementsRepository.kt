package com.bancodemo.app.data

import com.bancodemo.app.data.remote.BancoDemoApi
import com.bancodemo.app.domain.AccountSummary
import com.bancodemo.app.domain.Movement
import com.bancodemo.app.domain.MovementFilter
import com.bancodemo.app.domain.MovementsPage

interface MovementsRepository {
    suspend fun getAccountSummary(): AccountSummary
    suspend fun getMovements(filter: MovementFilter, page: Int, pageSize: Int = DEFAULT_PAGE_SIZE): MovementsPage
    suspend fun getMovement(id: String): Movement

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}

class DefaultMovementsRepository(private val api: BancoDemoApi) : MovementsRepository {

    override suspend fun getAccountSummary(): AccountSummary =
        apiCall { api.getAccountSummary().toDomain() }

    override suspend fun getMovements(filter: MovementFilter, page: Int, pageSize: Int): MovementsPage =
        try {
            apiCall { api.getMovements(page = page, pageSize = pageSize, kind = filter.query).toDomain() }
        } catch (e: AppException.Unauthorized) {
            MovementsPage.empty(page)
        }

    override suspend fun getMovement(id: String): Movement =
        apiCall { api.getMovement(id).toDomain() }
}
