package com.bancodemo.app.data.demo

import android.os.Bundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Escenarios del backend (cabecera X-Demo-Scenario). Solo builds debug. */
enum class DemoScenario(val header: String, val label: String) {
    NORMAL("normal", "Normal"),
    SLOW("slow-1200", "Lento (~1200 ms)"),
    FAIL_500("fail-500", "Error 500"),
    FAIL_401("fail-401", "No autorizado 401"),
    EMPTY("empty", "Lista vacía");

    companion object {
        fun fromHeader(value: String): DemoScenario? = entries.firstOrNull { it.header == value }
    }
}

data class DemoConfig(
    val scenario: DemoScenario = DemoScenario.NORMAL,
    /** Retraso adicional (cabecera X-Demo-Delay-Ms, 0..3000) según el parámetro `kind` de la petición. */
    val delayByKindMs: Map<String, Int> = emptyMap(),
)

class DemoSettings {
    private val _config = MutableStateFlow(DemoConfig())
    val config: StateFlow<DemoConfig> = _config.asStateFlow()

    fun update(transform: (DemoConfig) -> DemoConfig) = _config.update(transform)
}

/**
 * Permite configurar los escenarios al lanzar la app, por ejemplo:
 * adb shell am start -n com.bancodemo.app/.MainActivity --es demoScenario fail-500
 * adb shell am start -n com.bancodemo.app/.MainActivity --ei delayCreditMs 2500
 */
object DemoLaunchOptions {
    const val EXTRA_SCENARIO = "demoScenario"
    const val EXTRA_DELAY_ALL_MS = "delayAllMs"
    const val EXTRA_DELAY_CREDIT_MS = "delayCreditMs"
    const val EXTRA_DELAY_DEBIT_MS = "delayDebitMs"
    const val MAX_DELAY_MS = 3000

    fun apply(extras: Bundle?, settings: DemoSettings) {
        if (extras == null) return
        settings.update { current ->
            current.copy(
                scenario = extras.getString(EXTRA_SCENARIO)?.let(DemoScenario::fromHeader) ?: current.scenario,
                delayByKindMs = current.delayByKindMs.toMutableMap().apply {
                    readDelay(extras, EXTRA_DELAY_ALL_MS)?.let { put("all", it) }
                    readDelay(extras, EXTRA_DELAY_CREDIT_MS)?.let { put("credit", it) }
                    readDelay(extras, EXTRA_DELAY_DEBIT_MS)?.let { put("debit", it) }
                },
            )
        }
    }

    private fun readDelay(extras: Bundle, key: String): Int? =
        if (extras.containsKey(key)) extras.getInt(key).coerceIn(0, MAX_DELAY_MS) else null
}
