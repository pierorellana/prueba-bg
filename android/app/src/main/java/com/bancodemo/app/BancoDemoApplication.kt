package com.bancodemo.app

import android.app.Application

class BancoDemoApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(
            baseUrl = BuildConfig.API_BASE_URL,
            demoToolsEnabled = BuildConfig.DEBUG,
        )
    }
}
