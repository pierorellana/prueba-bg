package com.bancodemo.app.data.demo

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Añade las cabeceras de escenarios de demostración configuradas en [DemoSettings]. */
class DemoHeadersInterceptor(private val settings: DemoSettings) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val config = settings.config.value
        val request = chain.request()
        val builder = request.newBuilder()

        if (config.scenario != DemoScenario.NORMAL) {
            builder.header("X-Demo-Scenario", config.scenario.header)
        }

        val delayMs = request.url.queryParameter("kind")?.let { config.delayByKindMs[it] } ?: 0
        if (delayMs > 0) {
            builder.header("X-Demo-Delay-Ms", delayMs.coerceIn(0, DemoLaunchOptions.MAX_DELAY_MS).toString())
        }

        return chain.proceed(builder.build())
    }
}

/** Registra en Logcat (tag [TAG]) cada petición con contadores total y por ruta. */
class RequestCounterInterceptor : Interceptor {
    private val total = AtomicInteger(0)
    private val byPath = ConcurrentHashMap<String, AtomicInteger>()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val count = total.incrementAndGet()
        val pathCount = byPath.getOrPut(path) { AtomicInteger(0) }.incrementAndGet()
        val query = request.url.encodedQuery?.let { "?$it" }.orEmpty()
        Log.d(TAG, "#$count ${request.method} $path$query (ruta: $pathCount)")
        return chain.proceed(request)
    }

    companion object {
        const val TAG = "BancoDemoHttp"
    }
}
