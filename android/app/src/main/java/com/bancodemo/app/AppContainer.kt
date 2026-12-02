package com.bancodemo.app

import com.bancodemo.app.data.DefaultHomeRepository
import com.bancodemo.app.data.DefaultMovementsRepository
import com.bancodemo.app.data.HomeRepository
import com.bancodemo.app.data.MovementsRepository
import com.bancodemo.app.data.DefaultScheduledTransfersRepository
import com.bancodemo.app.data.ScheduledTransfersRepository
import com.bancodemo.app.data.demo.DemoSettings
import com.bancodemo.app.data.remote.BancoDemoApi
import com.bancodemo.app.data.remote.NetworkModule
import com.bancodemo.app.data.session.DefaultSessionRepository
import com.bancodemo.app.data.session.SessionRepository
import com.bancodemo.app.data.session.SessionStore

/** Contenedor de dependencias manual (sin framework de DI). */
class AppContainer(baseUrl: String, val demoToolsEnabled: Boolean) {

    val demoSettings = DemoSettings()

    val sessionStore = SessionStore()

    val api: BancoDemoApi = NetworkModule.createApi(
        baseUrl = baseUrl,
        client = NetworkModule.createOkHttpClient(
            demoSettings = demoSettings.takeIf { demoToolsEnabled },
            tokenProvider = { sessionStore.accessToken },
        ),
    )

    val sessionRepository: SessionRepository = DefaultSessionRepository(api, sessionStore)

    val homeRepository: HomeRepository = DefaultHomeRepository(api)

    val movementsRepository: MovementsRepository = DefaultMovementsRepository(api)

    val scheduledTransfersRepository: ScheduledTransfersRepository = DefaultScheduledTransfersRepository(api)
}
