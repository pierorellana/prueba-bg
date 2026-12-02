package com.bancodemo.app.data

import com.bancodemo.app.data.remote.BancoDemoApi
import com.bancodemo.app.domain.HomeOverview
import com.bancodemo.app.domain.Insight
import com.bancodemo.app.domain.Notification
import com.bancodemo.app.domain.Offer
import com.bancodemo.app.domain.Preferences
import java.math.BigDecimal

interface HomeRepository {
    suspend fun overview(): HomeOverview
    suspend fun offers(): List<Offer>
    suspend fun notifications(): List<Notification>
    suspend fun insights(): List<Insight>
    suspend fun preferences(): Preferences
}

/** Las secciones secundarias se guardan en memoria tras la primera consulta. */
class DefaultHomeRepository(private val api: BancoDemoApi) : HomeRepository {

    @Volatile private var cachedOffers: List<Offer>? = null
    @Volatile private var cachedNotifications: List<Notification>? = null
    @Volatile private var cachedInsights: List<Insight>? = null
    @Volatile private var cachedPreferences: Preferences? = null

    override suspend fun overview(): HomeOverview = apiCall {
        val dto = api.getHomeOverview()
        HomeOverview(dto.greeting, BigDecimal(dto.availableBalance), dto.currency, dto.recentCount)
    }

    override suspend fun offers(): List<Offer> = cachedOffers ?: apiCall {
        api.getOffers().items.map { Offer(it.id, it.title, it.description) }
    }.also { cachedOffers = it }

    override suspend fun notifications(): List<Notification> = cachedNotifications ?: apiCall {
        api.getNotifications().items.map { Notification(it.id, it.title, it.read) }
    }.also { cachedNotifications = it }

    override suspend fun insights(): List<Insight> = cachedInsights ?: apiCall {
        api.getInsights().items.map { Insight(it.category, BigDecimal(it.monthlyAmount)) }
    }.also { cachedInsights = it }

    override suspend fun preferences(): Preferences = cachedPreferences ?: apiCall {
        api.getPreferences().let { Preferences(it.theme, it.showAmounts) }
    }.also { cachedPreferences = it }
}
