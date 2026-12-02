package com.bancodemo.app

import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.DefaultMovementsRepository
import com.bancodemo.app.data.remote.NetworkModule
import com.bancodemo.app.domain.MovementFilter
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

class DefaultMovementsRepositoryTest {

    private lateinit var server: MockWebServer
    private lateinit var repository: DefaultMovementsRepository

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        val api = NetworkModule.createApi(server.url("/").toString(), NetworkModule.createOkHttpClient(null))
        repository = DefaultMovementsRepository(api)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun movements_areParsedWithExactAmountsAndNullableMerchant() = runTest {
        server.enqueue(
            MockResponse().setHeader("Content-Type", "application/json").setBody(
                """
                {"items":[{"id":"mov-0001","title":"Compra de prueba","merchant":null,"amount":"-24.35",
                "currency":"USD","kind":"debit","occurredAtUtc":"2026-11-15T14:35:00Z","status":"posted",
                "description":"Transacción sintética de demostración"}],
                "page":1,"pageSize":20,"totalItems":1,"hasNextPage":false}
                """.trimIndent(),
            ),
        )

        val page = repository.getMovements(MovementFilter.DEBIT, page = 1)

        val request = server.takeRequest()
        assertEquals("/api/accounts/demo/movements?page=1&pageSize=20&kind=debit", request.path)
        assertEquals(1, page.items.size)
        assertEquals(BigDecimal("-24.35"), page.items.first().amount)
        assertNull(page.items.first().merchant)
    }

    @Test
    fun serverError_isMappedToServerException() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(500)
                .setBody("""{"code":"SIMULATED_FAILURE","message":"Falla","traceId":"t"}"""),
        )

        val error = runCatching { repository.getAccountSummary() }.exceptionOrNull()

        assertTrue(error is AppException.Server)
    }

    @Test
    fun missingMovement_isMappedToNotFound() = runTest {
        server.enqueue(
            MockResponse().setResponseCode(404)
                .setBody("""{"code":"NOT_FOUND","message":"No existe el movimiento 'x'.","traceId":"t"}"""),
        )

        val error = runCatching { repository.getMovement("x") }.exceptionOrNull()

        assertTrue(error is AppException.NotFound)
        assertEquals("No existe el movimiento 'x'.", (error as AppException.NotFound).serverMessage)
    }
}
