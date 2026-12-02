package com.bancodemo.app.data.remote

import com.bancodemo.app.data.demo.DemoHeadersInterceptor
import com.bancodemo.app.data.demo.DemoSettings
import com.bancodemo.app.data.demo.RequestCounterInterceptor
import com.bancodemo.app.data.session.AuthInterceptor
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {

    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = true
    }

    /**
     * @param demoSettings no nulo solo en debug.
     * @param tokenProvider token de la sesión de demostración, si existe.
     */
    fun createOkHttpClient(demoSettings: DemoSettings?, tokenProvider: () -> String? = { null }): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenProvider))
            .apply {
                if (demoSettings != null) {
                    addInterceptor(DemoHeadersInterceptor(demoSettings))
                    addInterceptor(RequestCounterInterceptor())
                }
            }
            .build()

    fun createApi(baseUrl: String, client: OkHttpClient): BancoDemoApi =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(BancoDemoApi::class.java)
}
